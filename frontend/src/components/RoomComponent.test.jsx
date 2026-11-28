import {describe, expect, it} from 'vitest';
import {act, screen, waitFor} from '@testing-library/react';
import RoomComponent from './RoomComponent';
import {fakeStomp, mockFetch, renderPage, task} from '../test/helpers';

const openRoom = ({current = task(), status = 'connected', session = true} = {}) => {
    if (session) {
        sessionStorage.setItem('room-1', JSON.stringify({roomId: 'room-1', userId: 'alice'}));
    }
    const answer = current instanceof Error || current.status ? current : {body: current};
    const fetch = mockFetch({'GET /api/room/room-1': answer});
    const page = renderPage(<RoomComponent/>, {path: '/room/:roomId', url: '/room/room-1', stomp: fakeStomp(status)});
    return {...page, fetch};
};

describe('RoomComponent', () => {
    it('sends a stranger to the join form with the invite filled in', () => {
        openRoom({session: false});
        expect(screen.getByTestId('location')).toHaveTextContent('/?invite=room-1');
    });

    it('loads the round and tells the server the player is here', async () => {
        const {stomp} = openRoom({current: task({name: 'Login page'})});
        expect(await screen.findByDisplayValue('Login page')).toBeInTheDocument();
        expect(screen.getByText('55')).toBeInTheDocument();
        expect(stomp.published).toContainEqual({destination: '/app/enter/room-1', body: 'alice'});
    });

    it('shows the result after a refresh', async () => {
        const result = {average: 8, elapsedTime: 1000, votesAmount: 2, votes2names: {'8.0': ['Alice', 'Bob']}};
        openRoom({current: task({result})});
        expect(await screen.findByText('8 points')).toBeInTheDocument();
    });

    it('follows the room live: players, name, result and the next round', async () => {
        const {stomp} = openRoom();
        await screen.findByText('55');

        act(() => stomp.push('/task/players/room-1', {
            alice: {username: 'Alice', vote: 5, online: true},
            bob: {username: 'Bob', vote: null, online: false},
        }));
        expect(screen.getByText('Alice')).toHaveClass('person--voter');
        expect(screen.getByText('Bob')).toHaveClass('person--offline');

        act(() => stomp.push('/task/name/room-1', 'Checkout'));
        expect(screen.getByDisplayValue('Checkout')).toBeInTheDocument();

        act(() => stomp.push('/task/result/room-1', {average: 5, elapsedTime: 1000, votesAmount: 1, votes2names: {'5.0': ['Alice']}}));
        expect(screen.getByText('Statistics')).toBeInTheDocument();

        act(() => stomp.push('/task/new/room-1', task({taskId: 'task-2'})));
        expect(screen.queryByText('Statistics')).not.toBeInTheDocument();
        expect(screen.getByText('55')).toBeInTheDocument();
    });

    it('goes back to the start page when the room is gone', async () => {
        openRoom({current: {status: 404, body: {error: 'Room room-1 not found'}}});
        await waitFor(() => expect(screen.getByTestId('location').textContent).toBe('/'));
        expect(sessionStorage.getItem('room-1')).toBeNull();
    });

    it('stays in the room when the server is just down', async () => {
        openRoom({current: new TypeError('Failed to fetch'), status: 'lost'});
        expect(await screen.findByRole('status')).toBeInTheDocument();
        expect(screen.getByTestId('location')).toHaveTextContent('/room/room-1');
        expect(sessionStorage.getItem('room-1')).not.toBeNull();
    });

    it('says when the connection is lost and keeps the player in the room', async () => {
        openRoom({status: 'lost'});
        expect(await screen.findByRole('status')).toHaveTextContent('Connection lost');
        expect(screen.getByTestId('location')).toHaveTextContent('/room/room-1');
    });

    it('tells the server the player left the room page', async () => {
        const {stomp, unmount} = openRoom();
        await screen.findByText('55');
        unmount();
        expect(stomp.published).toContainEqual({destination: '/app/leave/room-1', body: 'alice'});
    });
});
