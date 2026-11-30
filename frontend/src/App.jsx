import './App.css';
import Bar from './Components/Bar';
import {useState, useEffect} from "react";

function App() {
    const [position,setPosition] = useState(50);
    useEffect(() => {

        const interval = setInterval(() => {
            setPosition(previous => {
                if(previous >50) {
                    return Math.max(50,previous-1)
                }
                if(previous <50) {
                    return Math.min(50,previous+1)
                }
                return 50;
            });

        },500);

        return () => clearInterval(interval);

    }, []);

    function jaugeBarMoveLeft(){
        setPosition(previous => Math.max(0,previous-5));
    }
    function jaugeBarmoveRight(){
        setPosition(previous => Math.min(100,previous+5));
    }
    function resetJaugeBarPosition(){
        setPosition(50);
    }
    return (
        <div className="background">

            <div className="performance-container">
                <Bar position={position} />
            </div>

            {/* à supprimer Juste Test pour la bar voir si elle bouge */}
            <div className="test-buttons">

                <button onClick={jaugeBarMoveLeft}>
                    Gauche
                </button>

                <button onClick={resetJaugeBarPosition}>
                    Reset
                </button>

                <button onClick={jaugeBarmoveRight}>
                    Droite
                </button>

                <span>{position}%</span>

            </div>
        </div>
    );
}

export default App;