import React, {useEffect} from  'react';
import { useState } from 'react';
import {getOne} from './utils/rest_calls';
import styles from './styles/table.module.css';

function FindOneComp({handleChangeFunc}) {
    const [res, setRes] = useState(null);
    
    function OptionalRes({res}) {
        console.log("AA" + res);
        if(res != null) {
            return (
                <table className={styles.table}>
                    <tbody>
                        <tr>
                            <td>{res.id}</td>
                            <td>{res.date}</td>
                            <td>{res.location}</td>
                            <td>{res.artist.name}</td>
                            <td>{res.numberOfAvailableSeats}</td>
                            <td>{res.numberOfTakenSeats}</td>
                        </tr>
                    </tbody>
                </table>
            );
        }
        
        return (
            <></>
        );
    }
    
    async function handleChange(event) {
        setRes(await handleChangeFunc(event.target.value));
    }
    
    return (
        <>
            <h2>Find show by id</h2>
            <form id="findOneForm">
                <h3>Id: </h3>
                <input type="text" id="findOneInput" onChange={handleChange}/>
            </form>
            
            <OptionalRes res={res} />
        </>
    );
}

export default FindOneComp;