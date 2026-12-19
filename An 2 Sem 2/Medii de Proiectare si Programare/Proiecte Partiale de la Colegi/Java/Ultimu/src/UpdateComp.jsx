import React, {useEffect} from  'react';
import { useState } from 'react';

function UpdateComp({updateFunc}) {
    const [selectedId, setSelectedId] = useState("");
    const [date, setDate] = useState("");
    const [location, setLocation] = useState("");
    const [artistId, setArtistId] = useState("");
    const [availableSeats, setAvailableSeats] = useState("");
    const [takenSeats, setTakenSeats] = useState(""); 
    
    function handleUpdate(event) {
        let showDto = {
            date: date,
            location: location,
            idArtist: artistId,
            numberOfAvailableSeats: availableSeats,
            numberOfTakenSeats: takenSeats
        };
        
        updateFunc(selectedId, showDto);
        event.preventDefault();
    }
    
    return (
        <>
            <h2>Update a show</h2>
            <form onSubmit={handleUpdate}>
                <h3>Show id: </h3>
                <input type="number" onChange={event => setSelectedId(event.target.value)}></input>
                <br />
                
                <h3>Date: </h3>
                <input type="datetime-local" onChange={event => setDate(event.target.value.replace("T", " "))}></input>
                <br />
                
                <h3>Location: </h3>
                <input type="text" onChange={event => setLocation(event.target.value)}></input>
                <br />
                
                <h3>Artist id: </h3>
                <input type="number" onChange={event => setArtistId(event.target.value)}></input>
                <br />
                
                <h3>Number of available seats: </h3>
                <input type="number" onChange={event => setAvailableSeats(event.target.value)}></input>
                <br />
                
                <h3>Number of taken seats: </h3>
                <input type="number" onChange={event => setTakenSeats(event.target.value)}></input>
                <br />
                
                <input type="submit" value="Update"/>
            </form>
        </>
    );
}

export default UpdateComp;