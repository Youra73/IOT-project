import './WrongnoteCounter.css'

function WrongnoteCounter({wrongNoteCount}) {
    return (
        <div className="wrongnote-counter">
            <p>Nombre de notes incorrectes:</p>
            <span key={wrongNoteCount} className= { wrongNoteCount > 0 ? "increase-animation" : ""}>
                {wrongNoteCount}
            </span>
        </div>
    );
}

export default WrongnoteCounter;