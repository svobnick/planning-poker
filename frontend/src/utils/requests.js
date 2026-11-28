import {API_URL} from './api';

// An error the user can read: the server's own message, or a plain one when the server is down.
export class ApiError extends Error {
    constructor(status, message) {
        super(message);
        this.status = status;
    }
}

const parseBody = async (response) => {
    const text = await response.text();
    if (!response.ok) {
        let message = response.statusText || 'Something went wrong';
        try {
            message = JSON.parse(text).error ?? message;
        } catch {
            // not JSON, keep the status text
        }
        throw new ApiError(response.status, message);
    }
    return text ? JSON.parse(text) : null;
};

const send = (path, init) => fetch(API_URL + path, init)
    .catch(() => {
        throw new ApiError(0, 'Server is not available, try again in a moment');
    })
    .then(parseBody);

const postRequest = (path, params) => send(path, {
    method: 'POST',
    headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json',
    },
    body: typeof params === 'string' ? params : JSON.stringify(params)
});

const getRequest = (path) => send(path);

export {getRequest, postRequest};
