import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Layout({ children }) {
    const { user, isAdmin, logout } = useAuth();
    const navigate = useNavigate();
    const doLogout = () => { logout(); navigate('/login'); };

    return (
        <div className="app">
            <header className="topbar">
                <div className="logo">Точно не озон</div>
                <nav>
                    <NavLink to="/parcels" className={({isActive}) => isActive ? 'active' : ''}>Посылки</NavLink>
                    {isAdmin && <NavLink to="/cells" className={({isActive}) => isActive ? 'active' : ''}>Ячейки</NavLink>}
                    {isAdmin && <NavLink to="/users" className={({isActive}) => isActive ? 'active' : ''}>Пользователи</NavLink>}
                    {isAdmin && <NavLink to="/stats" className={({isActive}) => isActive ? 'active' : ''}>Статистика</NavLink>}
                </nav>
                <div className="right">
                    <span>{user?.fullName}</span>
                    <button className="link-btn" onClick={doLogout}>Выйти</button>
                </div>
            </header>
            <main className="content">{children}</main>
        </div>
    );
}