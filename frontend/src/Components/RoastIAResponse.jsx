import './RoastIAResponse.css'
import { useEffect, useRef } from "react";

function RoastIAResponse({roast,pression}) {

    const lastSpokenRoast = useRef(null);
    //react function to synchronize the RoastIAResponse with vocal synthesis
    useEffect(() => {
        if (roast === null || roast === undefined) {
            return;
        }

        const utterance = new SpeechSynthesisUtterance(roast);
        utterance.lang = "fr-FR";
        utterance.rate = 0.95;

        if (lastSpokenRoast.current === roast) {
            return;
        }
        lastSpokenRoast.current = roast;

        // speak() queues the utterance: a roast arriving during the previous one waits for its turn
        window.speechSynthesis.speak(utterance);


    }, [roast]);

    if (roast === null || roast === undefined) {
        return null;
    }

    return(
        <div className={`roast-bubble ${pression}`}>
            <p>{roast}</p>
        </div>
    )
}
export default RoastIAResponse;