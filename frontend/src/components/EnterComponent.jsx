import {useRef, useState} from 'react';
import {useNavigate, useSearchParams} from 'react-router';
import {postRequest} from '../utils/requests';

import '../styles/layout/_enter.scss';
import '../styles/layout/_field.scss';
import '../styles/layout/_error.scss';
import '../styles/layout/_join.scss';

const EnterComponent = () => {
    const [searchParams] = useSearchParams();
    const [username, setUsername] = useState('');
    const [roomId, setRoomId] = useState(() => searchParams.get('invite') ?? '');
    const [nameError, setNameError] = useState(false);
    const [roomError, setRoomError] = useState(false);
    const nameRef = useRef(null);
    const roomRef = useRef(null);
    const navigate = useNavigate();

    const enterRoom = (response) => navigate(`/room/${response.roomId}`, {state: response});

    const requireName = () => {
        if (username.trim() === '') {
            setNameError(true);
            nameRef.current.focus();
            return false;
        }
        return true;
    };

    const onCreateClick = () => {
        if (!requireName()) {
            return;
        }
        postRequest('/create', {username: username.trim()})
            .then(enterRoom)
            .catch((error) => console.error('Create room failed', error));
    };

    const onJoinClick = () => {
        if (roomId.trim() === '') {
            setRoomError(true);
            roomRef.current.focus();
            return;
        }
        if (!requireName()) {
            return;
        }
        postRequest('/join', {username: username.trim(), roomId: roomId.trim()})
            .then(enterRoom)
            .catch(() => {
                setRoomError(true);
                roomRef.current.focus();
            });
    };

    return (
        <div className="enter">

            <div className="field">
                <label className="field__label" htmlFor="name">Your name</label>
                <br/>
                <input
                    ref={nameRef}
                    value={username}
                    onChange={(event) => {
                        setUsername(event.target.value);
                        setNameError(false);
                    }}
                    type="text"
                    className={nameError ? 'field__control error' : 'field__control'}
                    id="name"/>
            </div>

            <button className="enter__border-button"
                    type="button"
                    onClick={onCreateClick}
                    style={{
                        width: '100%',
                        margin: '0.5rem 0',
                    }}>
                Create room
            </button>

            <div className="enter__break">
                <p>or</p>
            </div>

            <div className="join">
                <div className="join__group">
                    <label className="join__group-label" htmlFor="join">Join the room</label>
                    <br/>
                    <input
                        ref={roomRef}
                        value={roomId}
                        onChange={(event) => {
                            setRoomId(event.target.value);
                            setRoomError(false);
                        }}
                        type="text"
                        className={roomError ? 'join__group-control error' : 'join__group-control'}
                        id="join"
                        placeholder="Enter room id"/>
                </div>

                <button className="join__button"
                        type="button"
                        onClick={onJoinClick}>
                    Join
                </button>

            </div>
        </div>
    );
};

export default EnterComponent;
