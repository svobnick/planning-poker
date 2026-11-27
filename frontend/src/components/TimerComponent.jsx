import {useEffect, useState} from 'react';

import '../styles/layout/_timer.scss';
import {postRequest} from '../utils/requests';
import {useRoom} from '../context/RoomContext';

export const formatTime = (millis) => {
    const totalSeconds = Math.max(0, Math.floor(millis / 1000));
    const minutes = String(Math.floor(totalSeconds / 60) % 60).padStart(2, '0');
    const seconds = String(totalSeconds % 60).padStart(2, '0');
    return `${minutes}:${seconds}`;
};

const TimerComponent = () => {
    const {roomId, task, result} = useRoom();
    const [now, setNow] = useState(() => Date.now());
    const showResult = result != null;

    useEffect(() => {
        if (showResult) {
            return;
        }
        const timer = setInterval(() => setNow(Date.now()), 1000);
        return () => clearInterval(timer);
    }, [showResult]);

    const elapsed = showResult ? result.elapsedTime : now - task.startAt;

    const finishVote = () => postRequest(`/finish/${roomId}`, task.taskId);
    const startVote = () => postRequest(`/start/${roomId}`, task.taskId);

    return (
        <div className="timer">
            <div className="timer__counter">{formatTime(elapsed)}</div>
            <button className="timer__button" onClick={showResult ? startVote : finishVote}>
                {showResult ? 'Start' : 'Stop'}
            </button>
        </div>
    );
};

export default TimerComponent;
