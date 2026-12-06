import './Bar.css';

function Bar({position, BDgif}) {
    return(
        <div className="bar">
            <div className="color-bar"></div>
            <div className="jauge-bar" style={{left:`${position}%`}}>
                {BDgif && <img key={BDgif.id} src={BDgif.src} alt="" className="gif-sur-jauge" />}
            </div>
        </div>
    )
}
export default Bar;