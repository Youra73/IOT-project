import './Bar.css';

function Bar({position, gifObj}) {
    return(
        <div className="bar">
            <div className="color-bar"></div>
            <div className="jauge-bar" style={{left:`${position}%`}}>
                {gifObj && <img key={gifObj.id} src={gifObj.src} alt="" className="gif-sur-jauge" />}
            </div>
        </div>
    )
}
export default Bar;