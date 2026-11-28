import {useCallback, useEffect, useMemo, useState} from 'react';
import {Navigate, useLocation, useParams} from 'react-router';

import Menu from './Menu';
import Task from './TaskComponent';
import Timer from './TimerComponent';
import Players from './PlayersComponent';
import Card from './CardComponent';
import Nav from './Nav';
import StatComponent from './StatComponent';

import '../styles/layout/_poker.scss';
import '../styles/layout/_title.scss';
import '../styles/layout/_content.scss';
import '../styles/layout/_poll.scss';
import '../styles/layout/_unit.scss';

import {useStomp} from '../context/StompContext';
import {RoomContext} from '../context/RoomContext';
import {getRequest} from '../utils/requests';

// Who I am in this room survives a page refresh through sessionStorage (one player per tab).
const loadSession = (roomId, state) => {
    if (state?.userId) {
        sessionStorage.setItem(roomId, JSON.stringify({roomId, userId: state.userId}));
        return {roomId, userId: state.userId};
    }
    const stored = sessionStorage.getItem(roomId);
    return stored ? JSON.parse(stored) : null;
};

const RoomComponent = () => {
    const {roomId} = useParams();
    const location = useLocation();
    const [session] = useState(() => loadSession(roomId, location.state));

    if (!session) {
        // Opened someone's room link without joining: go to the join form.
        return <Navigate to={`/?invite=${roomId}`} replace/>;
    }
    return <Room session={session} initialTask={location.state?.task ?? null}/>;
};

const Room = ({session, initialTask}) => {
    const {roomId, userId} = session;
    const {client, connected, status} = useStomp();
    const [task, setTask] = useState(initialTask);
    const [result, setResult] = useState(null);
    const [roomGone, setRoomGone] = useState(false);

    // Load the current round when the page opens and again after every (re)connect:
    // the round in navigation state may be stale, and messages sent while offline are lost.
    useEffect(() => {
        getRequest(`/room/${roomId}`)
            .then((current) => {
                setTask(current);
                setResult(current.result ?? null);
            })
            .catch((error) => {
                if (error.status === 404) {
                    // Rooms live in memory only, so after a backend restart the room is gone.
                    sessionStorage.removeItem(roomId);
                    setRoomGone(true);
                }
                // Otherwise the server is down: the reconnect will load the room again.
            });
    }, [roomId, connected]);

    useEffect(() => {
        if (!connected) {
            return;
        }
        const subscriptions = [
            client.subscribe(`/task/players/${roomId}`, (message) => {
                const players = JSON.parse(message.body);
                setTask((prev) => ({...prev, name2votes: players}));
            }),
            client.subscribe(`/task/name/${roomId}`, (message) => {
                setTask((prev) => ({...prev, name: message.body}));
            }),
            client.subscribe(`/task/result/${roomId}`, (message) => {
                setResult(JSON.parse(message.body));
            }),
            client.subscribe(`/task/new/${roomId}`, (message) => {
                setTask(JSON.parse(message.body));
                setResult(null);
            }),
        ];
        // Tell the server I'm here, so it knows who is still in the room (sent again after a reconnect).
        client.publish({destination: `/app/enter/${roomId}`, body: userId});
        return () => {
            subscriptions.forEach((s) => s.unsubscribe());
            if (client.connected) {
                client.publish({destination: `/app/leave/${roomId}`, body: userId});
            }
        };
    }, [client, connected, roomId, userId]);

    const taskId = task?.taskId;
    const updateTaskName = useCallback((name) => {
        setTask((prev) => ({...prev, name}));
        if (connected) {
            client.publish({
                destination: `/app/change-name/${roomId}`,
                body: JSON.stringify({taskId, taskname: name}),
            });
        }
    }, [client, connected, roomId, taskId]);

    const context = useMemo(
        () => ({roomId, userId, task, result, updateTaskName}),
        [roomId, userId, task, result, updateTaskName]
    );

    if (roomGone) {
        return <Navigate to="/" replace/>;
    }
    const offline = status === 'lost' && (
        <div className="poker__offline" role="status">Connection lost. Reconnecting…</div>
    );
    if (!task) {
        return offline || null; // still loading, or the server is down after a refresh
    }

    return (
        <RoomContext.Provider value={context}>
            <div className="poker">
                {offline}
                <Menu/>

                <div className="title">
                    <Task/>
                    <Timer/>
                </div>

                <div className="content">
                    <div className="poll">
                        {result != null ? <StatComponent/> : <Card key={task.taskId}/>}
                    </div>
                    <div className="unit">
                        <Players/>
                        <Nav/>
                    </div>
                </div>

            </div>
        </RoomContext.Provider>
    );
};

export default RoomComponent;
