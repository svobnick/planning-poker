import {useRoom} from '../context/RoomContext';

import '../styles/layout/_invite.scss';

const InviteComponent = () => {
    const {roomId} = useRoom();
    const inviteLink = `${window.location.origin}/?invite=${roomId}`;

    return (
        <div className="invite">
            <div className="invite__field">
                <label className="invite__field-label" htmlFor="invite">Invite player</label><br/>
                <input type="text" className="invite__field-control" id="invite"
                       value={inviteLink} readOnly/>
            </div>
            <button className="invite__button"
                    onClick={() => navigator.clipboard.writeText(inviteLink)}>
                Copy link
            </button>
        </div>
    );
};

export default InviteComponent;
