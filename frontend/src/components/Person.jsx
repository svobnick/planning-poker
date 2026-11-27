import '../styles/layout/_person.scss';

const Person = ({username, answered}) => (
    <div className={answered ? 'person person--voter' : 'person'}>
        {username}
    </div>
);

export default Person;
