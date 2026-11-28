import {useEffect, useRef, useState} from 'react';
import {useRoom} from '../context/RoomContext';

import '../styles/layout/_invite.scss';

const InviteComponent = () => {
    const {roomId} = useRoom();
    const inviteLink = `${window.location.origin}/?invite=${roomId}`;
    const [copied, setCopied] = useState(false);
    const inputRef = useRef(null);

    useEffect(() => {
        if (!copied) {
            return;
        }
        const timer = setTimeout(() => setCopied(false), 2000);
        return () => clearTimeout(timer);
    }, [copied]);

    const copy = () => {
        // The clipboard needs https (or localhost); otherwise select the link so it can be copied by hand.
        (navigator.clipboard?.writeText(inviteLink) ?? Promise.reject(new Error('no clipboard')))
            .then(() => setCopied(true))
            .catch(() => inputRef.current.select());
    };

    return (
        <div className="invite">
            <div className="invite__field">
                <label className="invite__field-label" htmlFor="invite">Invite player</label><br/>
                <input ref={inputRef} type="text" className="invite__field-control" id="invite"
                       value={inviteLink} readOnly onFocus={(event) => event.target.select()}/>
            </div>
            <button className="invite__button" onClick={copy}>
                {copied ? 'Copied!' : 'Copy link'}
            </button>
        </div>
    );
};

export default InviteComponent;
