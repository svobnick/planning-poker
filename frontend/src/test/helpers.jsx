import {render} from '@testing-library/react';
import {MemoryRouter, Route, Routes, useLocation} from 'react-router';
import {vi} from 'vitest';
import {RoomContext} from '../context/RoomContext';
import {StompContext} from '../context/StompContext';

// A fake backend: answers fetch calls by "METHOD /path" and records what was sent.
export const mockFetch = (routes) => {
    const fetch = vi.fn(async (url, init = {}) => {
        const key = `${init.method ?? 'GET'} ${url}`;
        const answer = routes[key];
        if (answer === undefined) {
            throw new Error(`unexpected request ${key}`);
        }
        if (answer instanceof Error) {
            throw answer;
        }
        const {status = 200, body = null} = typeof answer === 'function' ? answer(init) : answer;
        return new Response(body === null ? '' : JSON.stringify(body), {status});
    });
    vi.stubGlobal('fetch', fetch);
    return fetch;
};

export const sentBody = (fetch, key) => {
    const call = fetch.mock.calls.find(([url, init]) => `${init?.method ?? 'GET'} ${url}` === key);
    return call && (typeof call[1].body === 'string' && call[1].body.startsWith('{') ? JSON.parse(call[1].body) : call[1].body);
};

// A fake STOMP client: tests push messages into subscriptions and read what the page published.
export const fakeStomp = (status = 'connected') => {
    const handlers = {};
    const published = [];
    const client = {
        connected: status === 'connected',
        subscribe: vi.fn((destination, handler) => {
            handlers[destination] = handler;
            return {unsubscribe: () => delete handlers[destination]};
        }),
        publish: vi.fn((message) => published.push(message)),
    };
    const push = (destination, body) =>
        handlers[destination]({body: typeof body === 'string' ? body : JSON.stringify(body)});
    return {client, published, push, value: {client, connected: status === 'connected', status}};
};

const Where = () => {
    const location = useLocation();
    return <div data-testid="location">{location.pathname + location.search}</div>;
};

export const renderPage = (element, {path = '/', url = '/', stomp = fakeStomp(), room = null} = {}) => {
    const content = room ? <RoomContext.Provider value={room}>{element}</RoomContext.Provider> : element;
    const result = render(
        <StompContext.Provider value={stomp.value}>
            <MemoryRouter initialEntries={[url]}>
                <Routes>
                    <Route path={path} element={<>{content}<Where/></>}/>
                    <Route path="*" element={<Where/>}/>
                </Routes>
            </MemoryRouter>
        </StompContext.Provider>
    );
    return {...result, stomp};
};

export const task = (overrides = {}) => ({
    taskId: 'task-1',
    roomId: 'room-1',
    name: '',
    startAt: Date.now(),
    result: null,
    name2votes: {
        alice: {username: 'Alice', vote: null, online: true},
        bob: {username: 'Bob', vote: null, online: true},
    },
    ...overrides,
});
