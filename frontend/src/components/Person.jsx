import '../styles/layout/_person.scss';

const Person = ({username, answered, offline}) => (
    <div className={['person', answered && 'person--voter', offline && 'person--offline'].filter(Boolean).join(' ')}
         title={offline ? 'Left the room' : undefined}>
        {username}
    </div>
);

export default Person;
