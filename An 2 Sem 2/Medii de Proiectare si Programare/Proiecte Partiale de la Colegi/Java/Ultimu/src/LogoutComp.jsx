import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import {disconnect} from './utils/websocket_calls';

function LogoutComp() {
    const navigate = useNavigate();   
    
    const handle_logout = function(e) {
        e.preventDefault();
        localStorage.removeItem('token');
        localStorage.removeItem('username');
        disconnect();
        navigate('/login');
    }
    
    const handle_no_logout = function(e) {
        e.preventDefault();
        disconnect();
        navigate('/login');
    }
    
    if(localStorage.getItem('token') !== null) {
        return (
            <div>
                <button onClick={handle_logout}>Logout</button>
            </div>
        );        
    }
    
    return (
        <div>
            <button onClick={handle_no_logout}>Go back to login page</button>
        </div>
    )
    
}

export default LogoutComp;