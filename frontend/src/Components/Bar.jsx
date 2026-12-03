import './Bar.css';

function Bar({position, gif}) {
    return(
        <div className="bar">
            <div className="color-bar"></div>
            <div className="jauge-bar" style={{left:`${position}%`}}>
                {gif && <img key={gif.id} src={gif.src} alt="" className="gif-sur-jauge" />}
            </div>
        </div>
    )
}
export default Bar;