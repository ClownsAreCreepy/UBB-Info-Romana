import React from 'react';
import { BrowserRouter as Router, Route, Routes } from 'react-router-dom';
import LoginComp from './LoginComp.jsx';
import ShowDisplay from './ShowDisplay.jsx';

const App = () => {
    return (
        <Router>
            <div className="container">
                <Routes>
                    <Route path="/" element={<LoginComp />} />
                    <Route path="/login" element={<LoginComp />} />
                    <Route path="/shows" element={<ShowDisplay />} />
                </Routes>
            </div>
        </Router>
    );
};

export default App;
