import { useEffect, useState } from 'react';
import Layout from '../components/Layout';
import { useAuth } from '../context/AuthContext';
import { getParcels, putParcel, takeParcel } from '../api/parcels';
import { getAddresses } from '../api/cells';

const SIZES = ['SMALL', 'MEDIUM', 'LARGE'];

export default function ParcelsPage() {
    const { user, isAdmin } = useAuth();
    const [parcels, setParcels] = useState([]);
    const [error, setError] = useState('');
    const [addresses, setAddresses] = useState([]);
    const [form, setForm] = useState({ phone: '', size: 'MEDIUM', lockerAddress: '' });
    const [takeCode, setTakeCode] = useState('');
    const [info, setInfo] = useState('');

    const load = async () => {
        try {
            const data = await getParcels();
            setParcels(isAdmin ? data : data.filter(p => p.userId === user.id));
        } catch (e) { setError(e.message); }
    };

    useEffect(() => {
        load();
        if (isAdmin) {
            getAddresses().then(list => {
                setAddresses(list);
                if (list.length) setForm(f => ({ ...f, lockerAddress: list[0] }));
            }).catch(() => {});
        }
        // eslint-disable-next-line
    }, []);

    const onPut = async (e) => {
        e.preventDefault();
        setError(''); setInfo('');
        try {
            const res = await putParcel(form);
            setInfo(`Посылка создана. Код получения: ${res.code}`);
            setForm({ ...form, phone: '' });
            load();
        } catch (e) { setError(e.message); }
    };

    const onTake = async (e) => {
        e.preventDefault();
        setError(''); setInfo('');
        try {
            const p = await takeParcel(takeCode.trim());
            setInfo(`Посылка выдана. ID: ${p.id}`);
            setTakeCode('');
            load();
        } catch (e) { setError(e.message); }
    };

    return (
        <Layout>
            <h2>Посылки</h2>
            {error && <div className="error">{error}</div>}
            {info && <div className="info">{info}</div>}

            <div className="row">
                {isAdmin && (
                    <form className="card" onSubmit={onPut}>
                        <h3>Отправить посылку</h3>
                        <label>Телефон
                            <input value={form.phone} onChange={e => setForm({ ...form, phone: e.target.value })} />
                        </label>
                        <label>Адрес
                            <select value={form.lockerAddress} onChange={e => setForm({ ...form, lockerAddress: e.target.value })}>
                                {addresses.map(a => <option key={a}>{a}</option>)}
                            </select>
                        </label>
                        <label>Размер
                            <select value={form.size} onChange={e => setForm({ ...form, size: e.target.value })}>
                                {SIZES.map(s => <option key={s}>{s}</option>)}
                            </select>
                        </label>
                        <button type="submit">Отправить</button>
                    </form>
                )}
                <form className="card" onSubmit={onTake}>
                    <h3>Получить посылку</h3>
                    <label>Код
                        <input value={takeCode} onChange={e => setTakeCode(e.target.value)} placeholder="12345" />
                    </label>
                    <button type="submit">Получить</button>
                </form>
            </div>

            <table className="table">
                <thead>
                <tr><th>ID</th><th>Код</th><th>User ID</th><th>Cell ID</th><th>Статус</th><th>Создано</th></tr>
                </thead>
                <tbody>
                {parcels.map(p => (
                    <tr key={p.id}>
                        <td>{p.id}</td>
                        <td>{p.code}</td>
                        <td>{p.userId}</td>
                        <td>{p.cellId ?? '—'}</td>
                        <td>{p.status}</td>
                        <td>{p.createdAt ? p.createdAt.replace('T', ' ').slice(0, 16) : ''}</td>
                    </tr>
                ))}
                </tbody>
            </table>
        </Layout>
    );
}