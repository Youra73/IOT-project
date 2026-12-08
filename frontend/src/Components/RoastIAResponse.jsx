import './RoastIAResponse.css'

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