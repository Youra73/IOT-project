import './StartupScreen.css';

function StartupScreen({isPlaying, onStart}) {
    return (
        <div className={`startup-screen ${isPlaying ? "hidden" : ""}`} aria-hidden={isPlaying}>
            <button className="start-button" onClick={onStart} disabled={isPlaying}> Start Game </button>
        </div>
    );
}

export default StartupScreen;