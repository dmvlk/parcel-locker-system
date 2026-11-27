import { useEffect, useState } from 'react';
import Layout from '../components/Layout';
import { getUsers, createUser, updateUser, deleteUser } from '../api/users';

const ROLES = ['USER', 'ADMIN'];

export default function UsersPage() {
    const [users, setUsers] = useState([]);
    const [search, setSearch] = useState('');
    const [edit, setEdit] = useState(null);
    const [error, setError] = useState('');

    const load = async (q) => {
        try { setUsers(await getUsers(q)); }
        catch (e) { setError(e.message); }
    };
    useEffect(() => { load(); }, []);

    const onSearch = (e) => { e.preventDefault(); load(search); };

    const onSave = async (e) => {
        e.preventDefault();
        setError('');
        try {
            const body = {
                fullName: edit.fullName,
                phone: edit.phone,
                email: edit.email || null,
                password: edit.password || null,
                role: edit.role
            };
            if (edit.id) await updateUser(edit.id, body);
            else await createUser(body);
            setEdit(null); load(search);
        } catch (e) { setError(e.message); }
    };

    const onDelete = async (id) => {
        if (!confirm(`Удалить пользователя ID=${id}?`)) return;
        try { await deleteUser(id); load(search); }
        catch (e) { setError(e.message); }
    };

    return (
        <Layout>
            <h2>Пользователи</h2>
            {error && <div className="error">{error}</div>}

            <div className="row">
                <form onSubmit={onSearch} className="row" style={{ margin: 0 }}>
                    <input placeholder="Поиск по телефону/ФИО" value={search} onChange={e => setSearch(e.target.value)} />
                    <button type="submit">Найти</button>
                </form>
                <button onClick={() => setEdit({ fullName: '', phone: '', email: '', password: '', role: 'USER' })}>
                    + Добавить
                </button>
            </div>

            {edit && (
                <form className="card" onSubmit={onSave}>
                    <h3>{edit.id ? `Редактировать #${edit.id}` : 'Новый пользователь'}</h3>
                    <label>ФИО
                        <input value={edit.fullName} onChange={e => setEdit({ ...edit, fullName: e.target.value })} />
                    </label>
                    <label>Телефон
                        <input value={edit.phone} onChange={e => setEdit({ ...edit, phone: e.target.value })} />
                    </label>
                    <label>Email
                        <input value={edit.email || ''} onChange={e => setEdit({ ...edit, email: e.target.value })} />
                    </label>
                    <label>Пароль {edit.id && '(оставьте пустым, чтобы не менять)'}
                        <input type="password" value={edit.password || ''} onChange={e => setEdit({ ...edit, password: e.target.value })} />
                    </label>
                    <label>Роль
                        <select value={edit.role} onChange={e => setEdit({ ...edit, role: e.target.value })}>
                            {ROLES.map(r => <option key={r}>{r}</option>)}
                        </select>
                    </label>
                    <div className="row">
                        <button type="submit">Сохранить</button>
                        <button type="button" className="secondary" onClick={() => setEdit(null)}>Отмена</button>
                    </div>
                </form>
            )}

            <table className="table">
                <thead><tr><th>ID</th><th>ФИО</th><th>Телефон</th><th>Email</th><th>Роль</th><th></th></tr></thead>
                <tbody>
                {users.map(u => (
                    <tr key={u.id}>
                        <td>{u.id}</td>
                        <td>{u.fullName}</td>
                        <td>{u.phone}</td>
                        <td>{u.email || '—'}</td>
                        <td>{u.role}</td>
                        <td>
                            <button onClick={() => setEdit({ ...u, password: '' })}>Изменить</button>
                            <button className="danger" onClick={() => onDelete(u.id)}>Удалить</button>
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>
        </Layout>
    );
}