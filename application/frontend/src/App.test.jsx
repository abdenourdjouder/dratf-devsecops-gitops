import { render, screen } from '@testing-library/react';
import { afterEach, describe, expect, it, vi } from 'vitest';
import App from './App';
afterEach(() => vi.restoreAllMocks());
describe('dashboard', () => {
  it('renders the platform title', () => {
    vi.stubGlobal('fetch', vi.fn(() => Promise.resolve({ ok: true, json: () => Promise.resolve([]) })));
    render(<App />);
    expect(screen.getByRole('heading', {name:/DevSecOps GitOps laboratory/i})).toBeInTheDocument();
  });
});
