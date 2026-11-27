import { useEffect, useState } from 'react';
import Layout from '../components/Layout';
import { getCells, createCell, updateCell, deleteCell } from '../api/cells';

const SIZES = ['SMALL', 'MEDIUM', 'LARGE'];
const STATUSES = ['FREE', 'OCCUPIED', 'NOT_WORKING'];

export default function CellsPage() {
    const [cells, setCells] = useState([]);
    const [error, setError] = useState('');
    const [search, setSearch] = useState('');
    const [statusFilter, setStatusFilter] = useState('');
    const [sizeFilter, setSizeFilter] = useState('');
    const [edit, setEdit] = useState(null);

    const load = async () => {
        try { setCells(await getCells()); }
        catch (e) { setError(e.message); }
    };
    useEffect(() => { load(); }, []);

    const visible = cells
        .filter(c => !search || c.lockerAddress.toLowerCase().includes(search.toLowerCase()))
        .filter(c => !statusFilter || c.status === statusFilter)
        .filter(c => !sizeFilter || c.sizeType === sizeFilter);

    const onSave = async (e) => {
        e.preventDefault();
        setError('');
        try {
            const body = {
                lockerAddress: edit.lockerAddress,
                cellNumber: Number(edit.cellNumber),
                sizeType: edit.sizeType,
                status: edit.status
            };
            if (edit.id) await updateCell(edit.id, body);
            else await createCell(body);
            setEdit(null);
            load();
        } catch (e) { setError(e.message); }
    };

    const onDelete = async (id) => {
        if (!confirm(`Удалить ячейку ID=${id}?`)) return;
        try { await deleteCell(id); load(); }
        catch (e) { setError(e.message); }
    };

    return (
        <Layout>
            <h2>Ячейки</h2>
            {error && <div className="error">{error}</div>}

            <div className="row">
                <input placeholder="Поиск по адресу" value={search} onChange={e => setSearch(e.target.value)} />
                <select value={statusFilter} onChange={e => setStatusFilter(e.target.value)}>
                    <option value="">Все статусы</option>
                    {STATUSES.map(s => <option key={s}>{s}</option>)}
                </select>
                <select value={sizeFilter} onChange={e => setSizeFilter(e.target.value)}>
                    <option value="">Все размеры</option>
                    {SIZES.map(s => <option key={s}>{s}</option>)}
                </select>
                <button onClick={() => setEdit({ lockerAddress: '', cellNumber: 1, sizeType: 'SMALL', status: 'FREE' })}>
                    + Добавить
                </button>
            </div>

            {edit && (
                <form className="card" onSubmit={onSave}>
                    <h3>{edit.id ? `Редактировать #${edit.id}` : 'Новая ячейка'}</h3>
                    <label>Адрес
                        <input value={edit.lockerAddress} onChange={e => setEdit({ ...edit, lockerAddress: e.target.value })} />
                    </label>
                    <label>Номер
                        <input type="number" min="1" value={edit.cellNumber} onChange={e => setEdit({ ...edit, cellNumber: e.target.value })} />
                    </label>
                    <label>Размер
                        <select value={edit.sizeType} onChange={e => setEdit({ ...edit, sizeType: e.target.value })}>
                            {SIZES.map(s => <option key={s}>{s}</option>)}
                        </select>
                    </label>
                    <label>Статус
                        <select value={edit.status} onChange={e => setEdit({ ...edit, status: e.target.value })}>
                            {STATUSES.map(s => <option key={s}>{s}</option>)}
                        </select>
                    </label>
                    <div className="row">
                        <button type="submit">Сохранить</button>
                        <button type="button" className="secondary" onClick={() => setEdit(null)}>Отмена</button>
                    </div>
                </form>
            )}

            <table className="table">
                <thead><tr><th>ID</th><th>Адрес</th><th>Номер</th><th>Размер</th><th>Статус</th><th></th></tr></thead>
                <tbody>
                {visible.map(c => (
                    <tr key={c.id}>
                        <td>{c.id}</td>
                        <td>{c.lockerAddress}</td>
                        <td>{c.cellNumber}</td>
                        <td>{c.sizeType}</td>
                        <td>{c.status}</td>
                        <td>
                            <button onClick={() => setEdit({ ...c })}>Изменить</button>
                            <button className="danger" onClick={() => onDelete(c.id)}>Удалить</button>
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>
        </Layout>
    );
}