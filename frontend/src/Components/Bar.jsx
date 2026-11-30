import './Bar.css';

function Bar({position}) {
    return(
        <div className="bar">
            <div className="wellplay-side"></div>
            <div className="badplay-side"></div>
            <div className="performance-bar" style={{left:`${position}%`}}></div>
        </div>
    )
}
export default Bar;