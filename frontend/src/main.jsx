import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import './index.css'; // Import the CSS file as a stylesheet
import App from './App'; // Import the actual React component

createRoot(document.getElementById('root')).render(
    <StrictMode>
        <App/>
    </StrictMode>,
);

