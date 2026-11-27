import {useNavigate} from 'react-router';

import '../styles/layout/_nav.scss';

const Nav = () => {
    const navigate = useNavigate();
    return (
        <div className="nav">
            <button className="nav__item" type="button" onClick={() => navigate('/about')}>About</button>
            <button className="nav__item" type="button" onClick={() => navigate('/rules')}>How It Works</button>
            <button className="nav__item" type="button" onClick={() => navigate('/contacts')}>Contacts</button>
        </div>
    );
};

export default Nav;
