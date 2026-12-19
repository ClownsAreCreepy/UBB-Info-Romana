import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import {login} from './utils/auth_rest_calls';
import styles from './styles/form_style.module.css';

function LoginComp() {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [errorMessage, setErrorMessage] = useState('');
    const navigate = useNavigate();   
    
    const handleLogin = async function(e) {
        e.preventDefault();
        
        try {
            const response = await login(username, password);
            if (response !== 'Invalid credentials') {
                localStorage.setItem('token', response);
                localStorage.setItem('username', username);
                navigate('/shows');
            } else {
                setErrorMessage('Invalid credentials');
            }
        } catch (error) {
            setErrorMessage('Invalid credentials' + error);
        }
    }
    
    const handleNoLogin = function(e) {
        e.preventDefault();
        navigate('/shows');
    }
    
    return (
        <div id='login'>
            <h2>Log into your account</h2>
            <form onSubmit={handleLogin}>
                <h3>Username</h3>
                <input type="text" id="fusername" name="username" required onChange={event => setUsername(event.target.value)} />
                
                <br />
                
                <h3>Password</h3>
                <input type="password" id="fpassword" name="password" required onChange={event => setPassword(event.target.value)} />
                
                <br /><br />
                
                <input type="submit" value="Login" />
            </form>
            <button onClick={handleNoLogin}>Continue without login</button>
            
            <br />
            {errorMessage && <div className={styles.error_message}>{errorMessage}</div>}
        
        </div>
    );
}

export default LoginComp;