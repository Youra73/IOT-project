import './App.css';
import Bar from './Components/Bar';
import {useState, useEffect,useRef} from "react";
import TemperatureEffect from "./Components/TemperatureEffect.jsx";
import StartupScreen from "./Components/StartupScreen.jsx";
import HeartbeatEffect from "./Components/Heartbeateffect.jsx";
import RoastIAResponse from "./Components/RoastIAResponse.jsx";

const gif = Object.values(import.meta.glob('./assets/**/*.gif',{eager:true,import:'default'}));

function App() {
    const [position,setPosition] = useState(0);
    const [temperature, setTemperature] = useState("normal")
    const [isPlaying, setIsPlaying] = useState(false);
    const [stress, setStress] = useState("normal");
    const [showGif, setShowGif] = useState(null);
    const gifRef = useRef(0);
    const [roast, setRoast] = useState(null);

    // Roast IA Response à supprimer
    const roasts = [
        "Même le silence aurait été plus mélodieux !",
        "Le piano mérite des excuses.",
        "Tu joues du piano ou tu testes sa résistance ?",
        "Beethoven vient de retirer son casque.",
        "Les fausses notes sont offertes aujourd'hui ?"
    ];
    // fin Roast IA Response à supprimer

    // fonction bouger jauge test qui seront supprimer lors du jeu final
    function jaugeBarMoveLeft(){
        setPosition(previous => Math.max(0,previous-5));
    }
    function jaugeBarmoveRight() {
        setPosition(previous => Math.min(100, previous + 5));

        const randomIndex = Math.floor(Math.random() * gif.length);

        gifRef.current++;

        setShowGif({
            src: gif[randomIndex],
            id: gifRef.current
        });

        // TEST TEMPORAIRE DE ROAST IA RESPONSE à supprimer
        const randomRoastIndex = Math.floor(Math.random() * roasts.length);
        setRoast(roasts[randomRoastIndex]);
        // fin TEST TEMPORAIRE DE ROAST IA RESPONSE à supprimer
    }
    // fin fonction test jauge bouger


    function resetJaugeBarPosition() {
        setPosition(0);
    }

    function StartGame() {
        setPosition(0);
        setIsPlaying(true);
        setShowGif(null);
    }

    useEffect(() => {
        if(!isPlaying) {
            return ;
        }
        const interval = setInterval(() => {
            setPosition(previous => Math.max(0, previous - 1));
        },500);
        return () => clearInterval(interval);
    }, [isPlaying]);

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


    useEffect(() => {
        if(showGif === null) {
            return;
        }
        const timeout = setTimeout(() => {
            setShowGif(null);
            setRoast(null);
        }, 4000);
        return () => clearTimeout(timeout);
    }, [showGif]);

    //**********************************
    // partie Return du composant App
    //**********************************
    return (
        <div className="background">

            <TemperatureEffect temperature={isPlaying? temperature:"normal"}/>
            <HeartbeatEffect stress={isPlaying? stress:"inactive"} />
            <StartupScreen  isPlaying={isPlaying} onStart={StartGame}/>
            <RoastIAResponse key={showGif?.id} roast={isPlaying? roast:null} />

            <div className="performance-bar">
                <Bar position={position} gif={isPlaying? showGif:null}/>
            </div>



            <button className="reset-button" onClick={resetJaugeBarPosition}  disabled={!isPlaying}> Reset </button>


            {/* à supprimer Juste Test pour la bar voir si elle bouge */}
            <div className="test-buttons">

                <button onClick={jaugeBarMoveLeft}  disabled={!isPlaying}>
                    Gauche
                </button>

                <button onClick={jaugeBarmoveRight} disabled={!isPlaying}>
                    Droite
                </button>
                {/* à supprimer Juste Test pour la bar voir si elle bouge */}


                <span>{position}%</span>

            </div>
        </div>
    );
}

export default App;