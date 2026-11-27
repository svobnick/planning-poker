import React, {useEffect, useState} from 'react';

import '../styles/layout/_players.scss';
import Person from './Person';
import Invite from './InviteComponent';
import {RoomContext} from "./RoomComponent";
import {useLocation} from "react-router";
import {useStomp} from "../context/StompContext";


const PlayersComponent = () => {
    const location = useLocation();
    const { client, connected } = useStomp();
    const [players, setPlayers] = useState([])
    const [room] = useState(null)

    useEffect(() => {
        let room = location.state
        let task = location.state.task
        setPlayers(task.name2votes)

        if (connected && room) {
            const subscription = client.subscribe(
                `/task/players/${room.roomId}`,
                (message) => {
                    const body = JSON.parse(message.body);
                    setPlayers(body);
                }
            );
            return () => {
                subscription.unsubscribe();
            };
        }
    }, [connected, client, location.state, room]);

    let playersIds = Object.keys(players).sort()
    return (
        <div className="players">
            <h2 className="players__title">Players</h2>
            <div className="players__person">
                {
                    playersIds.map((value, i) => {
                        let username = players[value].username
                        let answered = (players[value].vote !== null)
                        return <Person key={i} userId={value} username={username} answered={answered}/>
                    })
                }
            </div>

            <Invite/>
        </div>
    );
}

const PlayersContextWrapper = () => (
    <RoomContext.Consumer>
        {context =>
            <PlayersComponent context={context}/>
        }
    </RoomContext.Consumer>
)

export default PlayersContextWrapper;