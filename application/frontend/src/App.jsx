import { useEffect, useState } from 'react';
import { api } from './api';
const resources = [['Members', 'members'], ['Payments', 'payments'], ['Orders', 'orders'], ['Notifications', 'notifications']];
export default function App() {
  const [data, setData] = useState({});
  const [error, setError] = useState('');
  const [member, setMember] = useState({ name: '', email: '' });
  async function refresh() {
    try {
      const entries = await Promise.all(resources.map(async ([, key]) => [key, await api[key]()]));
      setData(Object.fromEntries(entries)); setError('');
    } catch (err) { setError(err.message); }
  }
  useEffect(() => { refresh(); }, []);
  async function submit(event) { event.preventDefault(); try { await api.addMember(member); setMember({name:'',email:''}); await refresh(); } catch (err) { setError(err.message); } }
  return <main><header><p>REFERENCE PLATFORM</p><h1>DevSecOps GitOps laboratory</h1><span>React · Spring Boot · MySQL · Helm · Kustomize · Argo CD</span></header>
    {error && <div role="alert" className="error">{error}</div>}
    <section className="composer"><h2>Create member</h2><form onSubmit={submit}><label>Name<input required value={member.name} onChange={e=>setMember({...member,name:e.target.value})}/></label><label>Email<input required type="email" value={member.email} onChange={e=>setMember({...member,email:e.target.value})}/></label><button>Add member</button></form></section>
    <section className="grid">{resources.map(([label,key])=><article key={key}><div><h2>{label}</h2><strong>{data[key]?.length ?? 0}</strong></div><ul>{data[key]?.slice(-4).map(item=><li key={item.id}><code>{JSON.stringify(item)}</code></li>)}</ul></article>)}</section></main>;
}
