import './StartupScreen.css';
import { useState } from 'react';

function StartupScreen({isPlaying, onStart, isLoggedIn, onLogin}) {
    const [password, setPassword] = useState("");
    const [error, setError] = useState(null);

    async function handleSubmit(event) {
        event.preventDefault();
        try {
            await onLogin(password);
            setError(null);
            setPassword("");
        } catch (error) {
            setError(error.message);
        }
    } 

    return (
        <div className={`startup-screen ${isPlaying ? "disparait" : ""}`} aria-hidden={isPlaying}>
            {isLoggedIn ? (
                <>
                    <button className="start-button" onClick={onStart} disabled={isPlaying}> Start the Roasting Game </button>
                    <p className= "title"> Commencez la partie en appuyant sur une touche du piano! </p> 
                </>
            ) : (
                <form className="login-form" onSubmit={handleSubmit}>
                    <input
                        className="password-input"
                        type="password"
                        value={password}
                        onChange={(event) => setPassword(event.target.value)}
                        placeholder="Mot de passe"
                        autoFocus
                    />
                    <button className="login-button" type="submit">  Se connecter </button>
                    {error && <p className="login-error">{error}</p>}
                </form> 
            )}
        </div>
    );
}

export default StartupScreen;