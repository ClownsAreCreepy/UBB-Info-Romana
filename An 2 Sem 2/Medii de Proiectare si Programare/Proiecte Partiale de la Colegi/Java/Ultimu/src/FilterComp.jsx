import React, {useEffect} from  'react';
import { useState } from 'react';
import {filterShows} from './utils/rest_calls';
import styles from './styles/table.module.css';

function FilterComp() {
    const [filteredShows, setFilteredShows] = useState([]);
    let rows = [];
    
    function ShowRow({show}) {
        return (
            <tr>
                <td>{show.id}</td>
                <td>{show.date}</td>
                <td>{show.location}</td>
                <td>{show.artist.name}</td>
                <td>{show.numberOfAvailableSeats}</td>
                <td>{show.numberOfTakenSeats}</td>
            </tr>
        );
    }

    filteredShows.forEach(s => {
        rows.push(<ShowRow show={s} key={s.id} />);
    });
    
    async function handleUpdate(event) {
        setFilteredShows(await filterShows(event.target.value));
    }
    
    return (
        <>
            <h2>Filter shows by date</h2>
            <br/>
            <h3>Choose date: </h3>
            <input type="date" onChange={handleUpdate} />
            <table className={styles.table}>
                <thead>
                    <tr>
                        <th>Id</th>
                        <th>Date</th>
                        <th>Location</th>
                        <th>Artist</th>
                        <th>Available Seats</th>
                        <th>Taken Seats</th>
                    </tr>
                </thead>
                <tbody>
                    {rows}
                </tbody>
            </table>
        </>
    );
    
}

export default FilterComp;