import {API_URL} from './api';

const parseBody = async (response) => {
    if (!response.ok) {
        throw new Error(`${response.status} ${response.statusText}`);
    }
    const text = await response.text();
    return text ? JSON.parse(text) : null;
};

const postRequest = (path, params) => fetch(API_URL + path, {
    method: 'POST',
    headers: {
        'Accept': 'application/json',
        'Content-Type': 'application/json',
    },
    body: typeof params === 'string' ? params : JSON.stringify(params)
}).then(parseBody);

const getRequest = (path) => fetch(API_URL + path).then(parseBody);

export {getRequest, postRequest};
