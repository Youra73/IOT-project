import './Heartbeateffect.css';

function HeartbeatEffect({ stress }) {
    return (
        <div className={`heartbeat-effect ${stress}`}></div>
    );
}

export default HeartbeatEffect;
