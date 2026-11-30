import './TemperatureEffect.css';

function TemperatureEffect({temperature}) {
    return (
        <div className={`temperature-effect ${temperature}`}>
            <div className="hott-border"></div>
            <div className='coldt-border'></div>
        </div>
    );
}

export default TemperatureEffect;