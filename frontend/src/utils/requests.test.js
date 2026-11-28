import {describe, expect, it} from 'vitest';
import {ApiError, getRequest, postRequest} from './requests';
import {mockFetch, sentBody} from '../test/helpers';

describe('requests', () => {
    it('sends JSON and reads JSON', async () => {
        const fetch = mockFetch({'POST /api/create': {body: {roomId: 'r1'}}});
        await expect(postRequest('/create', {username: 'Alice'})).resolves.toEqual({roomId: 'r1'});
        expect(sentBody(fetch, 'POST /api/create')).toEqual({username: 'Alice'});
    });

    it('sends a plain string as is', async () => {
        const fetch = mockFetch({'POST /api/finish/r1': {body: null}});
        await expect(postRequest('/finish/r1', 'task-1')).resolves.toBeNull();
        expect(sentBody(fetch, 'POST /api/finish/r1')).toBe('task-1');
    });

    it('turns the server error into a readable message', async () => {
        mockFetch({'GET /api/room/r1': {status: 409, body: {error: 'The room is full'}}});
        const error = await getRequest('/room/r1').catch((e) => e);
        expect(error).toBeInstanceOf(ApiError);
        expect(error.status).toBe(409);
        expect(error.message).toBe('The room is full');
    });

    it('explains when the server is down', async () => {
        mockFetch({'GET /api/room/r1': new TypeError('Failed to fetch')});
        const error = await getRequest('/room/r1').catch((e) => e);
        expect(error.status).toBe(0);
        expect(error.message).toMatch(/not available/);
    });
});
