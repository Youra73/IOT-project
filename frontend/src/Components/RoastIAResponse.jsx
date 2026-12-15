import './RoastIAResponse.css'
import { useEffect, useRef } from "react";

function RoastIAResponse({roast,pression}) {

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