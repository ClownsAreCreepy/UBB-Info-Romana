import {deleteShow} from './rest_calls';

let ws = null;

function mainDeleteShow(show) {
    console.log("Stergem o7 - " + show.id);
    deleteShow(show.id)
        .then(res => {
            alert("Show deleted successfully!");
        })
        .catch(error => {
            console.log(error.statusCode);
            alert(error.message);
        });
}

function delete_row_by_id(id) {
    let table = document.getElementById("mainDisplayTable");
    let rows = table.children[1].children;

    let rowToDelete = null;
    for(let i in rows) {
        let r = rows[i];
        let idTd = r.firstElementChild;
        if(idTd == undefined) 
            continue;
        if(idTd.innerHTML == id) {
            rowToDelete = r;
            break;
        }
    }

    //console.log(rowToDelete);
    if(rowToDelete !== null) {
        if(table.children[1].contains(rowToDelete))
            table.children[1].removeChild(rowToDelete);
    }
}

function createTableRow(show) {
    let newRow = document.createElement("tr");
    
    let td1 = document.createElement("td");
    td1.innerHTML = show.id;
    newRow.appendChild(td1);
    let td2 = document.createElement("td");
    td2.innerHTML = show.date;
    newRow.appendChild(td2);
    let td3 = document.createElement("td");
    td3.innerHTML = show.location;
    newRow.appendChild(td3);
    let td4 = document.createElement("td");
    td4.innerHTML = show.artist.name;
    newRow.appendChild(td4);
    let td5 = document.createElement("td");
    td5.innerHTML = show.numberOfAvailableSeats;
    newRow.appendChild(td5);
    let td6 = document.createElement("td");
    td6.innerHTML = show.numberOfTakenSeats;
    newRow.appendChild(td6);
    let td7 = document.createElement("td");
    let button = document.createElement("button");
    button.innerText = "Delete";
    button.onclick = (e) => mainDeleteShow(show);
    td7.appendChild(button);
    newRow.appendChild(td7);
    
    return newRow;
}

export function connect() {
    if(ws !== null)
        return;
    ws = new WebSocket('ws://localhost:8080/showsws');
    ws.onmessage = function(data){
        let message = JSON.parse(data.data);
        console.log(message);
        
        if(message.operation == "delete") {
            delete_row_by_id(message.deletedId);    
        }
        else if(message.operation == "save") {
            let tableBody = document.getElementById("mainDisplayTable").children[1];
            console.log(message.savedShow);
            tableBody.appendChild(createTableRow(message.savedShow));
        }
        else if(message.operation == "update") {
            let tableBody = document.getElementById("mainDisplayTable").children[1];
            delete_row_by_id(message.updatedShow.id);
            tableBody.appendChild(createTableRow(message.updatedShow));
        }
    }
    
    ws.onopen = function() {
        let curr_tok = localStorage.getItem("token");
        if(curr_tok !== null) {
            console.log("am trimis");
            console.log(curr_tok);
            ws.send("token=" + curr_tok);
            console.log("Connected!");
        }
    }
    //setConnected(true);
}

export function disconnect() {
    if (ws != null) {
        ws.close();
        ws = null;
    }
    //setConnected(false);
    console.log("Disconnected");
}
