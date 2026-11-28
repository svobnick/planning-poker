import {describe, expect, it} from 'vitest';
import {screen, waitFor} from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import Card from './CardComponent';
import {mockFetch, renderPage, sentBody, task} from '../test/helpers';

const room = {roomId: 'room-1', userId: 'alice', task: task()};

describe('CardComponent', () => {
    it('sends the picked card', async () => {
        const fetch = mockFetch({'POST /api/vote/room-1': {body: null}});
        renderPage(<Card/>, {room});
        await userEvent.click(screen.getByText('½'));
        expect(screen.getByText('½')).toHaveClass('vote-number');
        expect(sentBody(fetch, 'POST /api/vote/room-1')).toEqual({taskId: 'task-1', userId: 'alice', vote: 0.5});
    });

    it('drops the pick when the vote was not counted', async () => {
        mockFetch({'POST /api/vote/room-1': {status: 409, body: {error: 'The round is over'}}});
        renderPage(<Card/>, {room});
        await userEvent.click(screen.getByText('8'));
        await waitFor(() => expect(screen.getByText('8')).not.toHaveClass('vote-number'));
    });
});
