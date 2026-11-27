import '../styles/layout/_stat.scss';
import '../styles/layout/_result.scss';
import {postRequest} from '../utils/requests';
import {useRoom} from '../context/RoomContext';
import {formatTime} from './TimerComponent';

const formatCard = (value) => (value === 0.5 ? '½' : String(Math.round(value)));

const StatComponent = () => {
    const {roomId, task, result} = useRoom();
    const scores = Object.keys(result.votes2names).sort((a, b) => parseFloat(a) - parseFloat(b));

    const startVote = () => postRequest(`/start/${roomId}`, task.taskId);

    return (
        <div className="stat">
            <h2 className="stat__title">Statistics</h2>
            <div className="stat__data">
                <div className="stat__data-info">
                    <div className="result">
                        <h4 className="result__title">Average result:</h4>
                        <p className="result__text">
                            {result.votesAmount > 0 ? `${formatCard(result.average)} points` : '—'}
                        </p>
                    </div>
                    <div className="result">
                        <h4 className="result__title">Time:</h4>
                        <p className="result__text">{formatTime(result.elapsedTime)}</p>
                    </div>
                    <div className="result">
                        <h4 className="result__title">Votes:</h4>
                        <p className="result__text">{result.votesAmount}</p>
                    </div>
                </div>
                <div className="stat__data-details">
                    {scores.map((score) => (
                        <div className="result" key={score}>
                            <h4 className="result__title">{formatCard(parseFloat(score))}</h4>
                            <p className="result__text">{result.votes2names[score].join(', ')}</p>
                        </div>
                    ))}
                </div>
            </div>

            <button className="stat__button" onClick={startVote}>Play again</button>
        </div>
    );
};

export default StatComponent;
