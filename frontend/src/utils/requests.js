const postRequest = (url, params) => {
    return fetch(url, {
        method: 'POST',
        headers: {
            'Accept': 'application/json',
            'Content-Type': 'application/json',
        },
        body: typeof params === 'string' ? params : JSON.stringify(params)
    }).then(response => {
        return response.json();
    }).catch(error => {

    });
}

const getRequest = (url) => {
    return fetch(url, {}).then(response => {
        return response.json();
    });
};

export {getRequest, postRequest};