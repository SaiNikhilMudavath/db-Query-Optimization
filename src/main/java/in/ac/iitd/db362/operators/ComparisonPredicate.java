package in.ac.iitd.db362.operators;

import in.ac.iitd.db362.storage.Tuple;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Note: ONLY IMPLEMENT THE EVALUATE METHOD.
 * TODO: Implement the evaluate() method
 *
 * DO NOT CHANGE the constructor or existing member variables.
 *
 * A comparison predicate for simple atomic predicates.
 */
public class ComparisonPredicate implements Predicate {

    protected final static Logger logger = LogManager.getLogger();
    private final Object leftOperand;   // Either a constant or a column reference (String)
    private final String operator;        // One of: =, >, >=, <, <=, !=
    private final Object rightOperand;  // Either a constant or a column reference (String)

    public ComparisonPredicate(Object leftOperand, String operator, Object rightOperand) {
        this.leftOperand = leftOperand;
        this.operator = operator;
        this.rightOperand = rightOperand;
    }

    /**
     * Evaluate a tuple
     * @param tuple the tuple to evaluate
     * @return return true if leftOperator operator righOperand holds in that tuple
     */
    @Override
    public boolean evaluate(Tuple tuple) {
        // DO NOT REMOVE LOGGING ---
        logger.trace("Evaluating tuple " + tuple.getValues() + " with schema " + tuple.getSchema());
        logger.trace("[Predicate] " + leftOperand + " " + operator + " " + rightOperand);
        // -------------------------

        //TODO: Implement me!
        Object value=tuple.get(leftOperand.toString());
        if(operator.equals(">="))
        {
            // if(value instanceof Integer) return ((Integer)value >= (Integer)rightOperand);
            // else if(value instanceof Double) return ((Double)value >= (Double)rightOperand);
                 if(value instanceof Integer && rightOperand instanceof Integer) return ((Integer)value >= (Integer)rightOperand);
            else if(value instanceof Integer && rightOperand instanceof Double) return ((Integer)value >= (Double)rightOperand);
            else if(value instanceof Double && rightOperand instanceof Integer) return ((Double)value >= (Integer)rightOperand);
            else if(value instanceof Double && rightOperand instanceof Double) return ((Double)value >= (Double)rightOperand);
            else if(value instanceof Integer && rightOperand instanceof String)
            {
                try
                {
                    int num=Integer.parseInt((String) rightOperand);
                    return num>=(Integer)value; 
                }
                catch (NumberFormatException e) { return false;}
            }
            else if(value instanceof Double && rightOperand instanceof String)
            {
                try
                {
                    double num=Double.parseDouble((String) rightOperand);
                    return num>=(Double)value; 
                }
                catch (NumberFormatException e) { return false;}
            }
            else if(value instanceof String) return ((String)value).compareTo((String) rightOperand)>=0;

        }
        else if(operator.equals("<="))
        {
            if(value instanceof Integer && rightOperand instanceof Integer) return ((Integer)value <= (Integer)rightOperand);
            else if(value instanceof Integer && rightOperand instanceof Double) return ((Integer)value <= (Double)rightOperand);
            else if(value instanceof Double && rightOperand instanceof Integer) return ((Double)value <= (Integer)rightOperand);
            else if(value instanceof Double && rightOperand instanceof Double) return ((Double)value <= (Double)rightOperand);
            else if(value instanceof Integer && rightOperand instanceof String)
            {
                try
                {
                    int num=Integer.parseInt((String) rightOperand);
                    return num<=(Integer)value; 
                }
                catch (NumberFormatException e) {return false;}
            }
            else if(value instanceof Double && rightOperand instanceof String)
            {
                try
                {
                    double num=Double.parseDouble((String) rightOperand);
                    return num<=(Double)value; 
                }
                catch (NumberFormatException e) {return false;}
            }
            else if(value instanceof String) return ((String)value).compareTo((String) rightOperand)<=0;
        }
        else if(operator.equals(">"))
        {
            if(value instanceof Integer && rightOperand instanceof Integer) return ((Integer)value > (Integer)rightOperand);
            else if(value instanceof Integer && rightOperand instanceof Double) return ((Integer)value > (Double)rightOperand);
            else if(value instanceof Double && rightOperand instanceof Integer) return ((Double)value > (Integer)rightOperand);
            else if(value instanceof Double && rightOperand instanceof Double) return ((Double)value > (Double)rightOperand);
            else if(value instanceof Integer && rightOperand instanceof String)
            {
                try
                {
                    int num=Integer.parseInt((String) rightOperand);
                    return num>(Integer)value; 
                }
                catch (NumberFormatException e) { return false;}
            }
            else if(value instanceof Double && rightOperand instanceof String)
            {
                try
                {
                    double num=Double.parseDouble((String) rightOperand);
                    return num>(Double)value; 
                }
                catch (NumberFormatException e) {return false;}
            }
            else if(value instanceof String) return ((String)value).compareTo((String) rightOperand)>0;
            
        }
        else if(operator.equals("<"))
        {
            if(value instanceof Integer && rightOperand instanceof Integer) return ((Integer)value < (Integer)rightOperand);
            else if(value instanceof Integer && rightOperand instanceof Double) return ((Integer)value < (Double)rightOperand);
            else if(value instanceof Double && rightOperand instanceof Integer) return ((Double)value < (Integer)rightOperand);
            else if(value instanceof Double && rightOperand instanceof Double) return ((Double)value < (Double)rightOperand);
            else if(value instanceof Integer && rightOperand instanceof String)
            {
                try
                {
                    int num=Integer.parseInt((String) rightOperand);
                    return num<(Integer)value; 
                }
                catch (NumberFormatException e) { return false;}
            }
            else if(value instanceof Double && rightOperand instanceof String)
            {
                try
                {
                    double num=Double.parseDouble((String) rightOperand);
                    return num<(Double)value; 
                }
                catch (NumberFormatException e) { return false;}
            }
            else if(value instanceof String) return ((String)value).compareTo((String) rightOperand)<0;
        }
        else if(operator.equals("="))
        {
            if(value instanceof Integer && rightOperand instanceof Integer) return ((Integer)value == (Integer)rightOperand);
            else if(value instanceof Integer && rightOperand instanceof Double) return (((Integer)value).doubleValue() == ((Double)rightOperand).doubleValue());
            else if(value instanceof Double && rightOperand instanceof Integer) return (((Double)value).doubleValue() == ((Integer)rightOperand).doubleValue());
            else if(value instanceof Double && rightOperand instanceof Double) return ((Double)value == (Double)rightOperand);
            else if(value instanceof Integer && rightOperand instanceof String)
            {
                try
                {
                    int num=Integer.parseInt((String) rightOperand);
                    return num==(Integer)value; 
                }
                catch (NumberFormatException e) { return false;}
            }
            else if(value instanceof Double && rightOperand instanceof String)
            {
                try
                {
                    double num=Double.parseDouble((String) rightOperand);
                    return num==(Double)value; 
                }
                catch (NumberFormatException e) { return false;}
            }
            else if(value instanceof String) return (value.equals( (String) rightOperand));
        }
        else if(operator.equals("!="))
        {
            if(value instanceof Integer && rightOperand instanceof Integer) return ((Integer)value != (Integer)rightOperand);
            else if(value instanceof Integer && rightOperand instanceof Double) return (((Integer)value).doubleValue() != ((Double)rightOperand).doubleValue());
            else if(value instanceof Double && rightOperand instanceof Integer) return (((Double)value).doubleValue() != ((Integer)rightOperand).doubleValue());
            else if(value instanceof Double && rightOperand instanceof Double) return ((Double)value != (Double)rightOperand);
            else if(value instanceof Integer && rightOperand instanceof String)
            {
                try
                {
                    int num=Integer.parseInt((String) rightOperand);
                    return num!=(Integer)value; 
                }
                catch (NumberFormatException e) { return false;}
            }
            else if(value instanceof Double && rightOperand instanceof String)
            {
                try
                {
                    double num=Double.parseDouble((String) rightOperand);
                    return num!=(Double)value; 
                }
                catch (NumberFormatException e) {return false;}
            }
            else if(value instanceof String) return !(value.equals( (String) rightOperand));
        }
        return false;

        // Remove me after your implementation
    }

    // DO NOT REMOVE these functions! ---
    @Override
    public String toString() {
        return "ComparisonPredicate[" +
                "leftOperand=" + leftOperand +
                ", operator='" + operator + '\'' +
                ", rightOperand=" + rightOperand +
                ']';
    }
    public Object getLeftOperand() {
        return leftOperand;
    }

    public String getOperator() {
        return operator;
    }
    public Object getRightOperand() {
        return rightOperand;
    }

}
