import './RoastIAResponse.css'

function RoastIAResponse({roast}) {
    if (roast === null || roast === undefined) {
        return null;
    }

    return(
        <div className="roast-bubble">
            <p>{roast}</p>
        </div>
    )
}
export default RoastIAResponse;