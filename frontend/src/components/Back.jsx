import {useNavigate} from 'react-router';

import '../styles/layout/_back.scss';

const Back = () => {
    const navigate = useNavigate();
    return (
        <div className="back">
            <button className="back__button" type="button" onClick={() => navigate(-1)}>Go Back</button>
        </div>
    );
};

export default Back;
