import '../styles/layout/_players.scss';
import Person from './Person';
import Invite from './InviteComponent';
import {useRoom} from '../context/RoomContext';

const PlayersComponent = () => {
    const {task} = useRoom();
    const players = task.name2votes;
    const playersIds = Object.keys(players); // in the order they joined

    return (
        <div className="players">
            <h2 className="players__title">Players</h2>
            <div className="players__person">
                {playersIds.map((id) => (
                    <Person key={id}
                            username={players[id].username}
                            answered={players[id].vote !== null}
                            offline={players[id].online === false}/>
                ))}
            </div>

            <Invite/>
        </div>
    );
};

export default PlayersComponent;
