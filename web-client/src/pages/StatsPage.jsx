import { useEffect, useState } from 'react';
import Layout from '../components/Layout';
import { getStats } from '../api/stats';

export default function StatsPage() {
    const [stats, setStats] = useState(null);
    const [error, setError] = useState('');

    useEffect(() => { getStats().then(setStats).catch(e => setError(e.message)); }, []);

    return (
        <Layout>
            <h2>Статистика</h2>
            {error && <div className="error">{error}</div>}
            {!stats ? <p>Загрузка…</p> : (
                <div className="stats-grid">
                    <div className="card"><b>Пользователей</b><span>{stats.users}</span></div>
                    <div className="card"><b>Всего ячеек</b><span>{stats.cellsTotal}</span></div>
                    <div className="card"><b>Свободно</b><span>{stats.cellsFree}</span></div>
                    <div className="card"><b>Занято</b><span>{stats.cellsOccupied}</span></div>
                    <div className="card"><b>Нерабочих</b><span>{stats.cellsBroken}</span></div>
                    <div className="card"><b>Занятость</b><span>{stats.occupancyPercent.toFixed(1)}%</span></div>
                    <div className="card"><b>Ожидают</b><span>{stats.parcelsWaiting}</span></div>
                    <div className="card"><b>Получены</b><span>{stats.parcelsPickedUp}</span></div>
                </div>
            )}
            {stats && (
                <div className="row">
                    <div className="card" style={{ flex: 1 }}>
                        <b>По адресам</b>
                        <ul>
                            {Object.entries(stats.byAddress).map(([k, v]) => <li key={k}>{k} — {v}</li>)}
                        </ul>
                    </div>
                    <div className="card" style={{ flex: 1 }}>
                        <b>По размерам</b>
                        <ul>
                            {Object.entries(stats.bySize).map(([k, v]) => <li key={k}>{k} — {v}</li>)}
                        </ul>
                    </div>
                </div>
            )}
        </Layout>
    );
}