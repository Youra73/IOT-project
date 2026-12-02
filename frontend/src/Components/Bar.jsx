import './Bar.css';

function Bar({position}) {
    return(
        <div className="bar">
            <div className="color-bar"></div>
            <div className="jauge-bar" style={{left:`${position}%`}}></div>
        </div>
    )
}
export default Bar;