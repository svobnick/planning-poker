import {describe, expect, it} from 'vitest';
import {screen} from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import Timer, {formatTime} from './TimerComponent';
import {mockFetch, renderPage, sentBody, task} from '../test/helpers';

describe('TimerComponent', () => {
    it('formats time as mm:ss', () => {
        expect(formatTime(0)).toBe('00:00');
        expect(formatTime(61_999)).toBe('01:01');
        expect(formatTime(-5)).toBe('00:00');
    });

    it('stops the round', async () => {
        const fetch = mockFetch({'POST /api/finish/room-1': {body: null}});
        renderPage(<Timer/>, {room: {roomId: 'room-1', task: task(), result: null}});
        await userEvent.click(screen.getByText('Stop'));
        expect(sentBody(fetch, 'POST /api/finish/room-1')).toBe('task-1');
    });

    it('shows the round time once it is over', () => {
        const result = {average: 5, elapsedTime: 42_000, votesAmount: 1, votes2names: {}};
        renderPage(<Timer/>, {room: {roomId: 'room-1', task: task(), result}});
        expect(screen.getByText('00:42')).toBeInTheDocument();
        expect(screen.getByText('Start')).toBeInTheDocument();
    });
});
