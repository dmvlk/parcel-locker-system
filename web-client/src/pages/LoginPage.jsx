import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function LoginPage() {
    const { login, user } = useAuth();
    const navigate = useNavigate();
    const [phone, setPhone] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');

    if (user) { navigate('/', { replace: true }); }

    const onSubmit = async (e) => {
        e.preventDefault();
        setError('');
        try {
            await login(phone, password);
            navigate('/', { replace: true });
        } catch (err) {
            setError(err.message);
        }
    };

    return (
        <div className="auth-wrap">
            <form className="card auth-card" onSubmit={onSubmit}>
                <h1>Точно не озон</h1>
                <label>Телефон
                    <input value={phone} onChange={e => setPhone(e.target.value)} placeholder="+79123456789" />
                </label>
                <label>Пароль
                    <input type="password" value={password} onChange={e => setPassword(e.target.value)} />
                </label>
                {error && <div className="error">{error}</div>}
                <button type="submit">Войти</button>
            </form>
        </div>
    );
}