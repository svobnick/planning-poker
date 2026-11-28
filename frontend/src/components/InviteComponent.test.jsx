import {describe, expect, it, vi} from 'vitest';
import {screen} from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import Invite from './InviteComponent';
import {renderPage} from '../test/helpers';

describe('InviteComponent', () => {
    it('copies the invite link and says so', async () => {
        const user = userEvent.setup();
        const writeText = vi.spyOn(navigator.clipboard, 'writeText').mockResolvedValue();
        renderPage(<Invite/>, {room: {roomId: 'room-1'}});
        await user.click(screen.getByText('Copy link'));
        expect(writeText).toHaveBeenCalledWith(`${window.location.origin}/?invite=room-1`);
        expect(await screen.findByText('Copied!')).toBeInTheDocument();
    });

    it('selects the link when the clipboard is not allowed', async () => {
        const user = userEvent.setup();
        vi.spyOn(navigator.clipboard, 'writeText').mockRejectedValue(new Error('denied'));
        renderPage(<Invite/>, {room: {roomId: 'room-1'}});
        await user.click(screen.getByText('Copy link'));
        const input = screen.getByLabelText('Invite player');
        await vi.waitFor(() => expect(input.selectionEnd).toBe(input.value.length));
        expect(screen.getByText('Copy link')).toBeInTheDocument();
    });
});
