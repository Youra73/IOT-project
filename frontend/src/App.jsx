import './App.css';
import Bar from './Components/Bar';
import {useState, useEffect} from "react";
import temperatureEffect from "./Components/TemperatureEffect.jsx";
import TemperatureEffect from "./Components/TemperatureEffect.jsx";
import StartupScreen from "./Components/StartupScreen.jsx";
import HeartbeatEffect from "./Components/Heartbeateffect.jsx";

function App() {
    const [position,setPosition] = useState(0);
    const [temperature, setTemperature] = useState("normal")
    const [isPlaying, setIsPlaying] = useState(false);
    const [stress, setStress] = useState("normal");

    useEffect(() => {
        if(!isPlaying) {
            return ;
        }
        const interval = setInterval(() => {
            setPosition(previous => Math.max(0, previous - 1));
        },500);
        return () => clearInterval(interval);
    }, [isPlaying]);

    function jaugeBarMoveLeft(){
        setPosition(previous => Math.max(0,previous-5));
    }
    function jaugeBarmoveRight(){
        setPosition(previous => Math.min(100,previous+5));
    }
    function resetJaugeBarPosition() {
        setPosition(0);
    }

    function StartGame() {
        setPosition(0);
        setIsPlaying(true);
    }

    // TEST TEMPORAIRE DE TEMPERATURE
    useEffect(() => {

        const temperatures = ["cold", "normal", "hot", "normal"];

        let index = 0;

        const interval = setInterval(() => {

            index = (index + 1) % temperatures.length;

            setTemperature(temperatures[index]);

        }, 3000);

        return () => clearInterval(interval);

    }, []);
        // fin test temperature

    // TEST TEMPORAIRE DE STRESS
    useEffect(() => {
        const stressLevels = ["normal", "stressed", "normal","bradycardia"];

        let index = 0;

        const interval = setInterval(() => {
            index = (index + 1) % stressLevels.length;
            setStress(stressLevels[index]);
        }, 7000);

        return () => clearInterval(interval);
    },[]);
    // fin test stress


    useEffect(() => {
        if(isPlaying && position === 0) {
            const timeout = setTimeout(() => {
                setIsPlaying(false);
            }, 30000);
            return () => clearTimeout(timeout);
        }

    }, [position,isPlaying]);

    return (
        <div className="background">

            <TemperatureEffect temperature={isPlaying? temperature:"normal"}/>
            <HeartbeatEffect stress={isPlaying? stress:"inactive"} />

            <div className="performance-container">
                <Bar position={position} />
            </div>
            <StartupScreen  isPlaying={isPlaying} onStart={StartGame}/>


            <button className="reset-button" onClick={resetJaugeBarPosition}  disabled={!isPlaying}> Reset </button>


            {/* à supprimer Juste Test pour la bar voir si elle bouge */}
            <div className="test-buttons">

                <button onClick={jaugeBarMoveLeft}>
                    Gauche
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