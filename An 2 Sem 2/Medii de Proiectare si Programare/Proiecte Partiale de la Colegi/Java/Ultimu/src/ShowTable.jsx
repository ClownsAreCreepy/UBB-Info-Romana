import React, {useEffect} from  'react';
import { useState } from 'react';
import styles from './styles/table.module.css';

function ShowRow({show, deleteFunction}) {
    function handleDelete(event) {
        deleteFunction(show.id);
    }
    
    return (
        <tr>
            <td>{show.id}</td>
            <td>{show.date}</td>
            <td>{show.location}</td>
            <td>{show.artist.name}</td>
            <td>{show.numberOfAvailableSeats}</td>
            <td>{show.numberOfTakenSeats}</td>
            <td>
                <button onClick={handleDelete}>Delete</button>
            </td>
        </tr>
    );
}

function ShowTable({allShows, deleteFunction}) {
    let rows = [];
    allShows.forEach(s => {
        rows.push(<ShowRow show={s} key={s.id} deleteFunction={deleteFunction}/>);
    });
    
    return (
        <>
            <h2>All Shows</h2>
            <table className={styles.table} id="mainDisplayTable">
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

export default ShowTable;