import React, {useEffect, useState} from 'react';
import {useLocation} from 'react-router';

import Menu from './Menu';
import Task from './TaskComponent';
// import Timer from './TimerComponent';
import Players from './PlayersComponent';
import Card from './CardComponent';
import Nav from "./Nav";
import StatComponent from "./StatComponent";

import '../styles/layout/_poker.scss';
import '../styles/layout/_title.scss';
import '../styles/layout/_content.scss';
import '../styles/layout/_poll.scss';
import '../styles/layout/_unit.scss';

import {getRoomId} from "../utils/url-utils"
import {useStomp} from "../context/StompContext";

export const RoomContext = React.createContext({
    room: {},
    result: null
})

const RoomComponent = () => {
    const location = useLocation();
    const { client, connected } = useStomp();

    const [roomId, setRoomId] = useState(getRoomId(location.pathname))
    const [room, setRoom] = useState(location.state)
    const [result, setResult] = useState(null)

    useEffect(() => {
        if (room !== undefined) {
            localStorage.setItem(roomId, JSON.stringify(room));
        } else {
            const storedRoom = localStorage.getItem(roomId);
            if (storedRoom) {
                setRoom(JSON.parse(storedRoom));
            }
        }
    }, [room, roomId]);

    useEffect(() => {
        if (connected && room) {
            const resultSubscription = client.subscribe(
                `/task/result/${room.roomId}`,
                (message) => {
                    const resultMessage = JSON.parse(message.body);
                    setResult(resultMessage);
                }
            );

            const taskSubscription = client.subscribe(
                `/task/new/${room.roomId}`,
                (message) => {
                    const newTask = JSON.parse(message.body);
                    setRoom((prevRoom) => ({
                        ...prevRoom,
                        task: newTask,
                    }));
                    setResult(null);
                }
            );

            // Отписка при размонтировании компонента
            return () => {
                resultSubscription.unsubscribe();
                taskSubscription.unsubscribe();
            };
        }
    }, [client, connected, room]);

    return (
        <RoomContext.Provider value={room}>
            <div className="poker">
                <Menu/>

                <div className="title">
                    <Task/>
                    {/*<Timer/>*/}
                </div>

                <div className="content">
                    <div className="poll">
                        {
                            result != null ? <StatComponent/> : <Card/>
                        }
                    </div>
                    <div className="unit">
                        <Players/>
                        <Nav/>
                    </div>
                </div>

            </div>
        </RoomContext.Provider>
    );
}

export default RoomComponent;