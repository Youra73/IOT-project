import './App.css';
import Bar from './Components/Bar';

function App() {
    return (
        <div className="background">

            <div className="performance-container">
                <Bar position={75} />
            </div>

        </div>
    );
}

export default App;