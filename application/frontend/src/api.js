async function get(path) {
  const response = await fetch(path, { headers: { Accept: 'application/json' } });
  if (!response.ok) throw new Error(`${path}: HTTP ${response.status}`);
  return response.json();
}
export async function create(path, body) {
  const response = await fetch(path, { method: 'POST', headers: { Accept: 'application/json', 'Content-Type': 'application/json' }, body: JSON.stringify(body) });
  if (!response.ok) throw new Error(`${path}: HTTP ${response.status}`);
  return response.json();
}
export const api = {
  members: () => get('/api/members'),
  payments: () => get('/api/payments'),
  orders: () => get('/api/orders'),
  notifications: () => get('/api/notifications'),
  addMember: (value) => create('/api/members', value)
};
