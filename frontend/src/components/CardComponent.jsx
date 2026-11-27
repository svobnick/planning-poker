import {useState} from 'react';

import '../styles/layout/_card.scss';
import {postRequest} from '../utils/requests';
import {useRoom} from '../context/RoomContext';

const cards = [0.5, 1, 2, 3, 5, 8, 13, 21, 34, 55];

// Parent remounts this with key={taskId}, so the selection resets on a new round.
const CardComponent = () => {
    const {roomId, userId, task} = useRoom();
    const [selectedCard, setSelectedCard] = useState(null);

    const onClickChoice = (i) => {
        setSelectedCard(i);
        postRequest(`/vote/${roomId}`, {
            taskId: task.taskId,
            userId: userId,
            userName: task.name2votes[userId]?.username,
            vote: cards[i]
        }).catch((error) => console.error('Vote failed', error));
    };

    return (
        <div className="card__holder">
            {cards.map((value, i) => {
                const isSelected = selectedCard === i;
                return (
                    <div className={isSelected ? 'card vote-card' : 'card'}
                         key={value}
                         onClick={() => onClickChoice(i)}>
                        <p className={isSelected ? 'card__number vote-number' : 'card__number'}>
                            {i === 0 ? '½' : value}
                        </p>
                    </div>
                );
            })}
        </div>
    );
};

export default CardComponent;
