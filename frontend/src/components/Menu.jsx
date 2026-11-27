import {useNavigate} from 'react-router';

import '../styles/layout/_menu.scss';

const Menu = () => {
    const navigate = useNavigate();
    return (
        <div className="menu">
            <h1 className="menu__logo" onClick={() => navigate('/')}>Planning<br/> Poker</h1>
        </div>
    );
};

export default Menu;
