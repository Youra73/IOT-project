import './App.css';
import Bar from './Components/Bar';
import {useState, useEffect} from "react";
import temperatureEffect from "./Components/TemperatureEffect.jsx";
import TemperatureEffect from "./Components/TemperatureEffect.jsx";

function App() {
    const [position,setPosition] = useState(50);
    const [temperature, setTemperature] = useState("cold")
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

    // TEST TEMPORAIRE DE TEMPERATURE
    useEffect(() => {

        const temperatures = ["cold", "normal", "hot", "normal"];

        let index = 0;

        const interval = setInterval(() => {

            index = (index + 1) % temperatures.length;

            setTemperature(temperatures[index]);

        }, 5000);

        return () => clearInterval(interval);

    }, []);
        // fin test temperature

    return (
        <div className="background">

            <TemperatureEffect temperature={temperature}/>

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