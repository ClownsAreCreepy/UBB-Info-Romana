import React, {useEffect} from  'react';
import { useState } from 'react';
import {getShows, deleteShow, getOne, saveShow, updateShow} from './utils/rest_calls';
import {connect} from './utils/websocket_calls';
import ShowTable from './ShowTable.jsx';
import FindOneComp from './FindOneComp.jsx';
import FilterComp from './FilterComp.jsx';
import SaveComp from './SaveComp.jsx';
import UpdateComp from './UpdateComp.jsx';
import LogoutComp from './LogoutComp.jsx';


//starea va fi in comp mare
function ShowDisplay() {
    const [shows, setShows] = useState([]);
    
    useEffect(()=>{
        connect();
        console.log("USEEFECT");
		getShows().then(shows => setShows(shows));}, []);
    
    function mainSaveShow(show) {
        console.log("saving");
        saveShow(show.date, show.location, show.numberOfAvailableSeats, show.numberOfTakenSeats, show.idArtist)
            //.then(res => getShows())
            //.then(shows => {
            //    setShows(shows);
            //})
            .catch(error => alert(error.message));
    }
    
    function mainUpdateShow(id, show) {
        console.log("update");
        updateShow(id, show.date, show.location, show.numberOfAvailableSeats, show.numberOfTakenSeats, show.idArtist)
            .then(res => getShows())
                .then(shows => {
                    setShows(shows);
                })
                .catch(error => alert(error.message));
    }
    
    function mainDeleteShow(show) {
        console.log("Stergem o7 - " + show.id);
        deleteShow(show)
            .then(res => {
                alert("Show deleted successfully!");
                return getShows();
            })
            .then(shows => {
                //setShows(shows);
            })
            .catch(error => {
                console.log(error.statusCode);
                alert(error.message);
            });
    }
    
    function findOneFunc(id) {
        console.log("Cautam " + id);
        return getOne(id)
            .then(res => {
                return res;
            })
            .catch(error => console.log(error));
    }
    
    return (
        <>
            <LogoutComp />
            <FindOneComp handleChangeFunc={findOneFunc}/>
            <ShowTable allShows={shows} deleteFunction={mainDeleteShow} />
            <FilterComp />
            <SaveComp saveFunc={mainSaveShow}/>
            <UpdateComp updateFunc={mainUpdateShow} />
        </>
    );
}

export default ShowDisplay;