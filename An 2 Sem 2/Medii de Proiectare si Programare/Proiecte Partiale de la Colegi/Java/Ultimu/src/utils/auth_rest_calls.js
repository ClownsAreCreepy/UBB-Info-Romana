import {MUSICFESTIVAL_SHOWS_AUTH_URL} from './consts';

export function login(username, password) {
    let headers = new Headers();
    headers.append('Accept', 'application/json');
    headers.append('Content-Type', 'application/json');
    
    
    let request = new Request(
        MUSICFESTIVAL_SHOWS_AUTH_URL + "/login",
        {
            headers: headers,
            method: "POST",
            mode: 'cors',
            body: JSON.stringify({
                username: username,
                password: password
            })
        }
    );
    
    return fetch(request)
        .then(status)
        .then(resp => resp.text())
        .then(data => {
            return data;
        })
        .catch(error => {
            console.log(error);
            return Promise.reject(error);
        });
}