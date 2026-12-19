import {MUSICFESTIVAL_SHOWS_BASE_URL} from './consts';

function status(response) {
    let status = response.status;
    console.log('response status '+response.status);
    if (response.status >= 200 && response.status < 300) {
        return Promise.resolve(response);
    } else {
        return response.body.getReader().read()
            .then(t => {
                const decoder = new TextDecoder();
                let str = decoder.decode(t.value);
                if(status == 403) {
                    str = "Please login! " + str;
                }
                return Promise.reject(new Error(str));
            });
        
    }
}

function json(response) {
    return response.json()
}

export function getOne(id) {
    if(isNaN(id))
        return Promise.reject(new Error("Value is not a number!"));
    if(id == "")
        return Promise.resolve(null);
    
    let headers = new Headers();
    
    headers.append('Accept', 'application/json');
    //headers.append('Authorization', `Bearer ${localStorage.getItem('token')}`)
    
    let request = new Request(
        MUSICFESTIVAL_SHOWS_BASE_URL + '/' + id,
        {
            headers: headers,
            mode: 'cors'
        }
    );
    
    console.log("Before fetching for getOne");
    return fetch(request)
        .then(status)
        .then(json)
        .then(data => {
            console.log(data);
            return data;
        }).catch(error => {
            console.log(error);
            return Promise.reject(error);
        });
}

export function getShows() {
    let headers = new Headers();
    headers.append('Accept', 'application/json');
    //headers.append('Authorization', `Bearer ${localStorage.getItem('token')}`)
    
    let request = new Request(
        MUSICFESTIVAL_SHOWS_BASE_URL,
        {
            headers: headers,
            mode: 'cors'
        }
    );
    
    console.log("Before fetching for getAll");
    return fetch(request)
        .then(status)
        .then(json)
        .then(data => {
            console.log(data);
            return data; //nu facem aici si logica de afisare, ci doar primim datele, respectiv catch-uim erorile
        }).catch(error => {
            console.log(error);
            return Promise.reject(error);
        });
}

export function deleteShow(id) {
    let headers = new Headers();
    headers.append('Accept', 'application/json');
    headers.append('Authorization', `Bearer ${localStorage.getItem('token')}`);
    
    let request = new Request(
        MUSICFESTIVAL_SHOWS_BASE_URL + '/' + id,
        {
            method: "DELETE",
            headers: headers,
            mode: 'cors'
        }
    );
    
    console.log("Before fetching for delete");
    return fetch(request)
        .then(status) //nu mai punem .then(json) pentru ca primim inapoi un mesaj,  nu un obiect
        .then(data => {
            console.log(data);
            return data; 
        }).catch(error => {
            return Promise.reject(error);
        });
}

export function filterShows(date) {
    let headers = new Headers();
    headers.append('Accept', 'application/json');
    //headers.append('Authorization', `Bearer ${localStorage.getItem('token')}`)
    
    let request = new Request(
        MUSICFESTIVAL_SHOWS_BASE_URL + '?date=' + date,
        {
            headers: headers,
            mode: 'cors'
        }
    );
    
    console.log("Before fetching for filterShows");
    return fetch(request)
        .then(status)
        .then(json)
        .then(data => {
            console.log(data);
            return data;
        }).catch(error => {
            console.log(error);
            return Promise.reject(error);
        });
}

export function saveShow(date, location, numberOfAvailableSeats, numberOfTakenSeats, idArtist) {
    let headers = new Headers();
    headers.append('Accept', 'application/json');
    headers.append('Content-Type', 'application/json');
    headers.append('Authorization', `Bearer ${localStorage.getItem('token')}`)
    
    
    let request = new Request(
        MUSICFESTIVAL_SHOWS_BASE_URL,
        {
            headers: headers,
            method: "POST",
            mode: 'cors',
            body: JSON.stringify({
                date: date,
                location: location,
                numberOfAvailableSeats: numberOfAvailableSeats,
                numberOfTakenSeats: numberOfTakenSeats,
                idArtist: idArtist
            })
        }
    );
    
    console.log("Before fetching for saveShow");
    return fetch(request)
        .then(status)
        .then(json)
        .then(data => {
            console.log(data);
            return data;
        })
        .catch(error => {
            console.log(error);
            return Promise.reject(error);
        });
}

export function updateShow(id, date, location, numberOfAvailableSeats, numberOfTakenSeats, idArtist){
    let headers = new Headers();
    headers.append('Accept', 'application/json');
    headers.append('Content-Type', 'application/json');
    headers.append('Authorization', `Bearer ${localStorage.getItem('token')}`)
    
    let request = new Request(
        MUSICFESTIVAL_SHOWS_BASE_URL + '/' + id,
        {
            headers: headers,
            mode: 'cors',
            method: "PUT",
            body: JSON.stringify({
                date: date,
                location: location,
                numberOfAvailableSeats: numberOfAvailableSeats,
                numberOfTakenSeats: numberOfTakenSeats,
                idArtist: idArtist
            })
        }
    );
    
    console.log("Before fetching for saveShow");
    return fetch(request)
        .then(status)
        .then(json)
        .then(data => {
            console.log(data);
            return data;
        }).catch(error => {
            console.log(error);
            return Promise.reject(error);
        });
}
