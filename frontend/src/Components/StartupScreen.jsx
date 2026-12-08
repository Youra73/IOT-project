import './StartupScreen.css';

function StartupScreen({isPlaying, onStart}) {
    return (
        <div className={`startup-screen ${isPlaying ? "disparait" : ""}`} aria-hidden={isPlaying}>
            <button className="start-button" onClick={onStart} disabled={isPlaying}> Start the Roasting Game </button>
            <p className= "title"> Commencez la partie en appuyant sur une touche du piano! </p>
        </div>
    );
}

export default StartupScreen;