import {describe, expect, it} from 'vitest';
import {screen} from '@testing-library/react';
import Players from './PlayersComponent';
import {renderPage, task} from '../test/helpers';

describe('PlayersComponent', () => {
    it('shows players in join order, who voted and who left', () => {
        const name2votes = {
            zed: {username: 'Zed', vote: null, online: true},
            amy: {username: 'Amy', vote: 5, online: true},
            bob: {username: 'Bob', vote: null, online: false},
        };
        renderPage(<Players/>, {room: {roomId: 'room-1', task: task({name2votes})}});

        const people = screen.getAllByText(/Zed|Amy|Bob/);
        expect(people.map((p) => p.textContent)).toEqual(['Zed', 'Amy', 'Bob']);
        expect(screen.getByText('Amy')).toHaveClass('person--voter');
        expect(screen.getByText('Zed')).not.toHaveClass('person--voter');
        expect(screen.getByText('Bob')).toHaveClass('person--offline');
        expect(screen.getByText('Bob')).toHaveAttribute('title', 'Left the room');
    });
});
