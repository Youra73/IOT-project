import './App.css';
import Bar from './Components/Bar';
import {useState, useEffect,useRef} from "react";
import TemperatureEffect from "./Components/TemperatureEffect.jsx";
import StartupScreen from "./Components/StartupScreen.jsx";
import HeartbeatEffect from "./Components/Heartbeateffect.jsx";
import RoastIAResponse from "./Components/RoastIAResponse.jsx";
import { listenRoasts } from './api/events.js';
import { login, startSession } from './api/rest.js';
import endGameGif from './assets/EndRoast/endRoast.gif';
import WrongnoteCounter from "./Components/WrongnoteCounter.jsx";

const BDgif = Object.values(import.meta.glob(['./assets/**/*.gif', '!./assets/EndRoast/endRoast.gif'],{eager:true,import:'default'}));

function App() {
    const [position,setPosition] = useState(0);
    const [temperature, setTemperature] = useState("normal")
    const [isPlaying, setIsPlaying] = useState(false);
    const [stress, setStress] = useState("normal");
    const [gifObj, setgifObj] = useState(null);
    const gifCount = useRef(0);
    const [roast, setRoast] = useState(null);
    const [pression, setPression] = useState("normal");
    const [connected, setConnected] = useState({
        piano: true,
        temperature: true,
        stress: true,
        pression: true,
        arduino: true
    });

    const [token, setToken] = useState(null);
    const [showEndGameGifAndRoast, setShowEndGameGifAndRoast] = useState(false);
    const endGameRoast = " C'est CIAO j'ai plus de tympans";
    const [wrongNoteCount, setWrongNoteCount] = useState(0);

    // // Roast IA Response à supprimer
    // const roasts = [
    //     "Même le silence aurait été plus mélodieux !",
    //     "Le piano mérite des excuses.",
    //     "Tu joues du piano ou tu testes sa résistance ?",
    //     "Beethoven vient de retirer son casque.",
    //     "Les fausses notes sont offertes aujourd'hui ?"
    // ];
    // fin Roast IA Response à supprimer

    // fonction bouger jauge test qui seront supprimer lors du jeu final
    function jaugeBarMoveLeft(){
        setPosition(previous => Math.max(0,previous-5));
    }
    function jaugeBarmoveRight() {
        setPosition(previous => Math.min(100, previous + 5));

        const randomIndex = Math.floor(Math.random() * BDgif.length);

        gifCount.current++;

        setgifObj({
            src: BDgif[randomIndex],
            id: gifCount.current
        });

        // TEST TEMPORAIRE DE ROAST IA RESPONSE à supprimer
        const randomRoastIndex = Math.floor(Math.random() * roasts.length);
        setRoast(roasts[randomRoastIndex]);
        // fin TEST TEMPORAIRE DE ROAST IA RESPONSE à supprimer

        setWrongNoteCount(previousVALUE => previousVALUE + 1);

    }
    // fin fonction test jauge bouger


    function resetJaugeBarPosition() {
        setPosition(0);
        setIsPlaying(false);
        setgifObj(null);
        setRoast(null);
        setPression("normal"); setShowEndGameGifAndRoast(false);
        setWrongNoteCount(0);
    }

    async function handleLogin(password) {
        const newToken = await login(password);
        setToken(newToken);
    }

    async function StartTheGame() {
        window.speechSynthesis.speak(new SpeechSynthesisUtterance(''));

        if(token == null) {
            alert("Connecte toi d'abord avec le mot de passe");
            return;
        }
        try {
            await startSession(token);
        } catch (error) {
            alert(error.message);
            return;
        }

        setPosition(0);
        setIsPlaying(true);
        setgifObj(null);
        setRoast(null);
        setPression("normal");
        setShowEndGameGifAndRoast(false);
        setWrongNoteCount(0);
    }

    useEffect(() => {
        const stop = listenRoasts((newRoast) => {
            const randomIndex = Math.floor(Math.random() * BDgif.length);
            gifCount.current++;
            setgifObj({ src: BDgif[randomIndex], id: gifCount.current });
            setRoast(newRoast);
        });
        return stop; // closes the stream if App disappears
    }, []);

    useEffect(() => {
        if(!isPlaying) {
            return ;
        }
        const interval = setInterval(() => {
            setPosition(previous => Math.max(0, previous - 1));
        },500);
        return () => clearInterval(interval);
    }, [isPlaying]);

    // test temporaire de température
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

    // test temporaire de stress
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

    // test temporaire de pression
    useEffect(() => {

        const pressions = ["normal", "appuyer_fortement"];

        let index = 0;

        const interval = setInterval(() => {

            index = (index + 1) % pressions.length;

            setPression(pressions[index]);

        }, 3000);

        return () => clearInterval(interval);

    }, []);
    // fin test pression

    useEffect(() => {
        if(isPlaying && position === 0) {
            const timeoutGIFandRoast = setTimeout(() => {
                setShowEndGameGifAndRoast(true);
            }, 20000);
            const timeoutEnd = setTimeout(() => {
                setIsPlaying(false);
            }, 30000);

            return () => {
                clearTimeout(timeoutGIFandRoast);
                clearTimeout(timeoutEnd);}
        }

    }, [position,isPlaying]);


    useEffect(() => {
        if(gifObj === null) {
            return;
        }
        const timeout = setTimeout(() => {
            setgifObj(null);
            setRoast(null);
        }, 4000);
        return () => clearTimeout(timeout);
    }, [gifObj]);

    useEffect(() => {

        if (connected.piano === false) {
            alert("Le piano est/a été déconnecté ou un problème est survenu avec le piano");
        }
        if (connected.temperature === false) {
            alert("Le capteur de température est/a été déconnecté ou un problème est survenu avec le capteur de température");
        }
        if (connected.stress === false) {
            alert("Le capteur cardiaque est/a été déconnecté ou un problème est survenu avec le capteur cardiaque");
        }
        if (connected.pression === false) {
            alert("Le capteur de pression est/a été déconnecté ou un problème est survenu avec le capteur de pression");
        }
        if (connected.arduino === false) {
            alert("L'Arduino est/a été déconnecté ou un problème est survenu avec l'Arduino");
        }
    }, [connected]);

    // test temporaire de déconnexion du piano à supprimer
    useEffect(() => {

        const timeout = setTimeout(() => {

            setConnected(previous => ({
                ...previous,
                piano: false
            }));

        }, 5000);

        return () => clearTimeout(timeout);

    }, []);
// fin Test temporaire de déconnexion du piano à supprimer


    //**********************************
    // partie Return du composant App
    //**********************************
    return (
        <div className="background">

            <TemperatureEffect temperature={isPlaying? temperature:"normal"}/>
            <HeartbeatEffect stress={isPlaying? stress:"inactive"} />
            <StartupScreen  isPlaying={isPlaying} onStart={StartTheGame} isLoggedIn={token != null} onLogin={handleLogin}/>
            <RoastIAResponse key={gifObj?.id} roast={isPlaying? roast:null} pression={pression} />
            <WrongnoteCounter wrongNoteCount={wrongNoteCount} />

            <div className="game-bar">
                <Bar position={position} gifObj={isPlaying? gifObj:null}/>
            </div>

            {isPlaying && showEndGameGifAndRoast && (
                <div className="end-game-roast">
                    <p className="end-game-text">{endGameRoast}</p>
                    <img src={endGameGif} alt="End Game Roast" className="end-game-gif" />
                </div>
            )}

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
            {/* à supprimer Juste Test pour la bar voir si elle bouge */}
        </div>
    );
}

export default App;