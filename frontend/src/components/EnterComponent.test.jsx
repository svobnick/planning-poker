import {describe, expect, it} from 'vitest';
import {screen} from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import EnterComponent from './EnterComponent';
import {mockFetch, renderPage, sentBody, task} from '../test/helpers';

const joined = {roomId: 'room-1', userId: 'alice', task: task()};

describe('EnterComponent', () => {
    it('needs a name before creating a room', async () => {
        const fetch = mockFetch({});
        renderPage(<EnterComponent/>);
        await userEvent.click(screen.getByText('Create room'));
        expect(screen.getByLabelText('Your name')).toHaveClass('error');
        expect(fetch).not.toHaveBeenCalled();
    });

    it('creates a room and opens it', async () => {
        const fetch = mockFetch({'POST /api/create': {body: joined}});
        renderPage(<EnterComponent/>);
        await userEvent.type(screen.getByLabelText('Your name'), '  Alice ');
        await userEvent.click(screen.getByText('Create room'));
        expect(await screen.findByTestId('location')).toHaveTextContent('/room/room-1');
        expect(sentBody(fetch, 'POST /api/create')).toEqual({username: 'Alice'});
    });

    it('fills the room from an invite link and joins it', async () => {
        const fetch = mockFetch({'POST /api/join': {body: joined}});
        renderPage(<EnterComponent/>, {url: '/?invite=room-1'});
        expect(screen.getByPlaceholderText('Enter room id')).toHaveValue('room-1');
        await userEvent.type(screen.getByLabelText('Your name'), 'Bob');
        await userEvent.click(screen.getByText('Join'));
        expect(await screen.findByTestId('location')).toHaveTextContent('/room/room-1');
        expect(sentBody(fetch, 'POST /api/join')).toEqual({username: 'Bob', roomId: 'room-1'});
    });

    it('says when the room is gone', async () => {
        mockFetch({'POST /api/join': {status: 404, body: {error: 'Room room-1 not found'}}});
        renderPage(<EnterComponent/>, {url: '/?invite=room-1'});
        await userEvent.type(screen.getByLabelText('Your name'), 'Bob');
        await userEvent.click(screen.getByText('Join'));
        expect(await screen.findByRole('alert')).toHaveTextContent('Room not found');
        expect(screen.getByPlaceholderText('Enter room id')).toHaveClass('error');
    });

    it('shows the server message, like a full room', async () => {
        mockFetch({'POST /api/join': {status: 409, body: {error: 'The room is full'}}});
        renderPage(<EnterComponent/>, {url: '/?invite=room-1'});
        await userEvent.type(screen.getByLabelText('Your name'), 'Bob');
        await userEvent.click(screen.getByText('Join'));
        expect(await screen.findByRole('alert')).toHaveTextContent('The room is full');
    });

    it('limits the name length like the server does', () => {
        renderPage(<EnterComponent/>);
        expect(screen.getByLabelText('Your name')).toHaveAttribute('maxLength', '40');
    });
});
