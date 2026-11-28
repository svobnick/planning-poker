import {describe, expect, it} from 'vitest';
import {screen} from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import Stat from './StatComponent';
import {mockFetch, renderPage, sentBody, task} from '../test/helpers';

const roomWith = (result) => ({roomId: 'room-1', task: task(), result});

describe('StatComponent', () => {
    it('shows the average, time and who picked what', () => {
        renderPage(<Stat/>, {
            room: roomWith({average: 5, elapsedTime: 75_000, votesAmount: 3, votes2names: {'13.0': ['Carol'], '0.5': ['Alice', 'Bob']}}),
        });
        expect(screen.getByText('5 points')).toBeInTheDocument();
        expect(screen.getByText('01:15')).toBeInTheDocument();
        expect(screen.getByText('Alice, Bob')).toBeInTheDocument();
        expect(screen.getAllByRole('heading', {level: 4}).map((h) => h.textContent).slice(3)).toEqual(['½', '13']);
    });

    it('shows a dash when nobody voted', () => {
        renderPage(<Stat/>, {room: roomWith({average: 0, elapsedTime: 0, votesAmount: 0, votes2names: {}})});
        expect(screen.getByText('—')).toBeInTheDocument();
    });

    it('starts the next round', async () => {
        const fetch = mockFetch({'POST /api/start/room-1': {body: task({taskId: 'task-2'})}});
        renderPage(<Stat/>, {room: roomWith({average: 0, elapsedTime: 0, votesAmount: 0, votes2names: {}})});
        await userEvent.click(screen.getByText('Play again'));
        expect(sentBody(fetch, 'POST /api/start/room-1')).toBe('task-1');
    });
});
